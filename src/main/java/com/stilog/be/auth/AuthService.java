package com.stilog.be.auth;

import com.stilog.be.global.error.ApiException;
import com.stilog.be.global.error.ErrorCode;
import com.stilog.be.global.security.JwtProvider;
import com.stilog.be.user.User;
import com.stilog.be.user.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final SocialTickets tickets;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final Duration refreshTokenLifetime;

    public AuthService(UserRepository userRepository, SocialTickets tickets,
                       RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder,
                       JwtProvider jwtProvider,
                       @Value("${app.jwt.refresh-token-days}") long refreshTokenDays) {
        this.tickets = tickets;
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtProvider = jwtProvider;
        this.refreshTokenLifetime = Duration.ofDays(refreshTokenDays);
    }

    @Transactional(readOnly = true)
    public EmailCheckResponse checkEmail(String email) {
        return new EmailCheckResponse(!userRepository.existsByEmail(normalize(email)));
    }

    @Transactional
    public TokenResponse signup(SignupRequest request) {
        String email = normalize(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new ApiException(ErrorCode.EMAIL_DUPLICATED);
        }
        User user = new User(email, passwordEncoder.encode(request.password()),
                request.name().trim(), Instant.now());
        try {
            userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            // 같은 이메일로 거의 동시에 가입한 경우 DB의 UNIQUE 조건에 걸린다.
            throw new ApiException(ErrorCode.EMAIL_DUPLICATED);
        }
        return issueTokens(user);
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(normalize(request.email()))
                .filter(found -> !found.isSocial() && passwordEncoder.matches(request.password(), found.getPassword()))
                .orElseThrow(() -> new ApiException(ErrorCode.LOGIN_FAILED));
        return issueTokens(user);
    }

    @Transactional
    public TokenResponse refresh(String refreshToken) {
        String tokenHash = hash(refreshToken);
        RefreshToken saved = refreshTokenRepository.findByTokenHash(tokenHash)
                .filter(token -> !token.isExpired(Instant.now()))
                .orElseThrow(() -> new ApiException(ErrorCode.INVALID_REFRESH_TOKEN));
        User user = saved.getUser();
        if (refreshTokenRepository.deleteByTokenHash(tokenHash) == 0) {
            throw new ApiException(ErrorCode.INVALID_REFRESH_TOKEN);
        }
        return issueTokens(user);
    }

    @Transactional
    public void logout(String refreshToken) {
        refreshTokenRepository.deleteByTokenHash(hash(refreshToken));
    }

    @Transactional
    SocialController.Result socialLogin(SocialClient.Profile profile) {
        var existing = userRepository.findBySocialId(profile.identity());
        if (existing.isPresent()) {
            return new SocialController.Result(false, issueTokens(existing.get()), null, null, null);
        }
        String token = tickets.generate();
        tickets.save("signup:" + token, profile.identity());
        return new SocialController.Result(true, null, token, profile.name(), profile.email());
    }

    @Transactional
    TokenResponse socialSignup(SocialController.Registration body) {
        String identity = tickets.consume("signup:" + body.signupToken());
        String email = normalize(body.email());
        if (userRepository.existsByEmail(email)) throw new ApiException(ErrorCode.EMAIL_DUPLICATED);
        try {
            User user = User.social(identity, email, body.name().trim());
            return issueTokens(userRepository.saveAndFlush(user));
        } catch (DataIntegrityViolationException ex) {
            throw new ApiException(ErrorCode.SOCIAL_DUPLICATED);
        }
    }

    TokenResponse issueTokens(User user) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String refreshToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        RefreshToken session = refreshTokenRepository.save(new RefreshToken(user, hash(refreshToken),
                Instant.now().plus(refreshTokenLifetime)));
        return new TokenResponse(jwtProvider.createAccessToken(user.getId(), session.getId()), refreshToken, user.isOnboarded());
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
