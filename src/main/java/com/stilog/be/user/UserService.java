package com.stilog.be.user;

import com.stilog.be.global.error.ApiException;
import com.stilog.be.global.error.ErrorCode;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final List<UserDataCleaner> dataCleaners;

    public UserService(UserRepository userRepository, List<UserDataCleaner> dataCleaners) {
        this.userRepository = userRepository;
        this.dataCleaners = dataCleaners;
    }

    /** 탈퇴한 사용자의 토큰이 아직 만료되지 않은 경우도 여기서 401로 걸러진다. */
    @Transactional(readOnly = true)
    public User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.UNAUTHORIZED));
    }

    @Transactional
    public User lockUser(Long userId) {
        return userRepository.lockUser(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.UNAUTHORIZED));
    }

    @Transactional(readOnly = true)
    public UserResponse getMe(Long userId) {
        return UserResponse.from(getUser(userId));
    }

    @Transactional
    public UserResponse updateProfile(Long userId, ProfileUpdateRequest request) {
        User user = getUser(userId);
        user.updateProfile(request.nickname().trim(), request.job());
        return UserResponse.from(user);
    }

    @Transactional
    public void withdraw(Long userId) {
        User user = getUser(userId);
        dataCleaners.forEach(cleaner -> cleaner.deleteByUserId(userId));
        userRepository.delete(user);
    }
}
