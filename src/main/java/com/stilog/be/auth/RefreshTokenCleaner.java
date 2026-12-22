package com.stilog.be.auth;

import com.stilog.be.user.UserDataCleaner;
import org.springframework.stereotype.Component;

@Component
public class RefreshTokenCleaner implements UserDataCleaner {

    private final RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenCleaner(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Override
    public void deleteByUserId(Long userId) {
        refreshTokenRepository.deleteByUserId(userId);
    }
}
