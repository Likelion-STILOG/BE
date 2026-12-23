package com.stilog.be.avatar;

import com.stilog.be.global.error.ApiException;
import com.stilog.be.global.error.ErrorCode;
import com.stilog.be.user.User;
import com.stilog.be.user.UserResponse;
import com.stilog.be.user.UserService;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AvatarService {

    private final AvatarRepository avatarRepository;
    private final UserService userService;

    public AvatarService(AvatarRepository avatarRepository, UserService userService) {
        this.avatarRepository = avatarRepository;
        this.userService = userService;
    }

    @Transactional
    public UserResponse saveProfile(Long userId, com.stilog.be.user.ProfileUpdateRequest profile,
                                    byte[] file, boolean removeAvatar) {
        if (removeAvatar && file != null) throw new ApiException(ErrorCode.INVALID_INPUT);
        userService.lockUser(userId);
        if (file != null) change(userId, file);
        if (removeAvatar) remove(userId);
        return userService.updateProfile(userId, profile);
    }

    @Transactional
    public AvatarResponse change(Long userId, byte[] data) {
        if (data.length > Avatar.MAX_BYTES) {
            throw new ApiException(ErrorCode.IMAGE_TOO_LARGE);
        }
        String contentType = detectType(data);
        User user = userService.getUser(userId);
        avatarRepository.deleteByUserId(userId);
        Avatar avatar = avatarRepository.save(new Avatar(user, contentType, data));
        user.changeAvatar("/api/avatars/" + avatar.getId());
        return new AvatarResponse(UserResponse.from(user).avatarUrl());
    }

    @Transactional
    public void remove(Long userId) {
        User user = userService.getUser(userId);
        avatarRepository.deleteByUserId(userId);
        user.changeAvatar(null);
    }

    @Transactional(readOnly = true)
    public Avatar get(String id) {
        return avatarRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.AVATAR_NOT_FOUND));
    }

    /** 확장자나 헤더는 속일 수 있으므로 파일의 앞부분을 직접 확인한다. */
    private static String detectType(byte[] data) {
        if (startsWith(data, 0xFF, 0xD8, 0xFF)) {
            return MediaType.IMAGE_JPEG_VALUE;
        }
        if (startsWith(data, 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A)) {
            return MediaType.IMAGE_PNG_VALUE;
        }
        throw new ApiException(ErrorCode.INVALID_IMAGE);
    }

    public static boolean startsWith(byte[] data, int... signature) {
        if (data.length < signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            if ((data[i] & 0xFF) != signature[i]) {
                return false;
            }
        }
        return true;
    }
}
