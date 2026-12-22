package com.stilog.be.user;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

public record UserResponse(
        Long id,
        String name,
        String email,
        String nickname,
        Job job,
        String avatarUrl,
        boolean onboarded
) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(),
                user.getNickname(), user.getJob(), toFullUrl(user.getAvatarUrl()), user.isOnboarded());
    }

    /** DB에는 경로만 저장하고, 응답할 때 서버 주소를 붙인다. */
    private static String toFullUrl(String path) {
        if (path == null) {
            return null;
        }
        return ServletUriComponentsBuilder.fromCurrentContextPath().path(path).toUriString();
    }
}
