package com.stilog.be.avatar;

import com.stilog.be.global.security.LoginUserId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.io.IOException;
import java.time.Duration;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "프로필 사진")
@RestController
public class AvatarController {

    private final AvatarService avatarService;

    public AvatarController(AvatarService avatarService) {
        this.avatarService = avatarService;
    }

    @Operation(summary = "프로필과 사진 함께 저장", description = "profile은 JSON, file은 선택입니다. 취소할 때는 호출하지 않습니다.")
    @org.springframework.web.bind.annotation.PatchMapping(value = "/api/users/me/profile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public com.stilog.be.user.UserResponse save(@LoginUserId Long userId,
            @jakarta.validation.Valid @RequestPart("profile") com.stilog.be.user.ProfileUpdateRequest profile,
            @RequestPart(value = "file", required = false) MultipartFile file,
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "false") boolean removeAvatar) throws IOException {
        return avatarService.saveProfile(userId, profile, file == null ? null : file.getBytes(), removeAvatar);
    }

    @Operation(summary = "프로필 사진 변경", description = "JPG 또는 PNG, 최대 5MB. form-data의 file 필드로 보내 주세요.")
    @PutMapping(value = "/api/users/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AvatarResponse change(@LoginUserId Long userId, @RequestPart("file") MultipartFile file)
            throws IOException {
        return avatarService.change(userId, file.getBytes());
    }

    @Operation(summary = "기본 이미지로 변경")
    @DeleteMapping("/api/users/me/avatar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@LoginUserId Long userId) {
        avatarService.remove(userId);
    }

    @Operation(summary = "프로필 사진 보기", description = "avatarUrl이 가리키는 주소입니다. img 태그의 src에 그대로 넣으면 됩니다.")
    @SecurityRequirements
    @GetMapping("/api/avatars/{id}")
    public ResponseEntity<byte[]> get(@PathVariable String id) {
        Avatar avatar = avatarService.get(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(avatar.getContentType()))
                // 사진을 바꾸면 주소도 바뀌므로 오래 캐시해도 된다.
                .cacheControl(CacheControl.maxAge(Duration.ofDays(30)))
                .body(avatar.getData());
    }
}
