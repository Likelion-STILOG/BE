package com.stilog.be.avatar;

import com.stilog.be.user.UserDataCleaner;
import org.springframework.stereotype.Component;

@Component
public class AvatarCleaner implements UserDataCleaner {

    private final AvatarRepository avatarRepository;

    public AvatarCleaner(AvatarRepository avatarRepository) {
        this.avatarRepository = avatarRepository;
    }

    @Override
    public void deleteByUserId(Long userId) {
        avatarRepository.deleteByUserId(userId);
    }
}
