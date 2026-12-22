package com.stilog.be.auth;

public enum SocialProvider {
    APPLE("https://appleid.apple.com/auth/authorize", "https://appleid.apple.com/auth/token", null),
    KAKAO("https://kauth.kakao.com/oauth/authorize", "https://kauth.kakao.com/oauth/token",
            "https://kapi.kakao.com/v2/user/me"),
    NAVER("https://nid.naver.com/oauth2.0/authorize", "https://nid.naver.com/oauth2.0/token",
            "https://openapi.naver.com/v1/nid/me");

    final String authorize;
    final String token;
    final String profile;

    SocialProvider(String authorize, String token, String profile) {
        this.authorize = authorize;
        this.token = token;
        this.profile = profile;
    }
}
