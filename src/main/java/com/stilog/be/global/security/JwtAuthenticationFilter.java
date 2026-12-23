package com.stilog.be.global.security;

import com.stilog.be.auth.RefreshTokenRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/** Authorization 헤더의 액세스 토큰을 확인해 로그인 상태로 만든다. */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String PREFIX = "Bearer ";

    private final JwtProvider jwtProvider;

    private final RefreshTokenRepository sessions;

    public JwtAuthenticationFilter(JwtProvider jwtProvider, RefreshTokenRepository sessions) {
        this.sessions = sessions;
        this.jwtProvider = jwtProvider;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith(PREFIX)) {
            try {
                var claims = jwtProvider.claims(header.substring(PREFIX.length()));
                Long userId = Long.valueOf(claims.getSubject());
                Long sid = claims.get("sid", Long.class);
                if (sid != null) {
                    sessions.activeUser(sid, userId, java.time.Instant.now()).ifPresent(user -> {
                        SecurityContext context = SecurityContextHolder.createEmptyContext();
                        var roles = user.isOnboarded() ? List.of(new SimpleGrantedAuthority("ONBOARDED"))
                                : List.<SimpleGrantedAuthority>of();
                        context.setAuthentication(new UsernamePasswordAuthenticationToken(userId, null, roles));
                        SecurityContextHolder.setContext(context);
                    });
                }
            } catch (JwtException | IllegalArgumentException e) {
                // 로그인하지 않은 상태로 진행하면 SecurityConfig에서 401을 돌려준다.
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }
}
