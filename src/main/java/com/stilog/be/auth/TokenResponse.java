package com.stilog.be.auth;

public record TokenResponse(String accessToken, String refreshToken, boolean onboarded) {
}
