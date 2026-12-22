package com.stilog.be.user;

import com.stilog.be.global.security.LoginUserId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "회원")
@RestController
@RequestMapping("/api/users/me")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "내 프로필 조회")
    @GetMapping
    public UserResponse getMe(@LoginUserId Long userId) {
        return userService.getMe(userId);
    }

    @Operation(summary = "프로필 저장", description = "온보딩과 프로필 수정에서 사용합니다. 사진은 별도 API로 올려 주세요.")
    @PatchMapping
    public UserResponse updateProfile(@LoginUserId Long userId, @Valid @RequestBody ProfileUpdateRequest request) {
        return userService.updateProfile(userId, request);
    }

    @Operation(summary = "회원 탈퇴", description = "모든 데이터가 삭제되며 복구할 수 없습니다.")
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void withdraw(@LoginUserId Long userId) {
        userService.withdraw(userId);
    }
}
