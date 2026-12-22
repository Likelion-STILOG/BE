package com.stilog.be.user;

public record UserResponse(
        Long id,
        String name,
        String email,
        String nickname,
        Job job,
        String avatarUrl
) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(),
                user.getNickname(), user.getJob(), user.getAvatarUrl());
    }
}
