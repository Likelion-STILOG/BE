package com.stilog.be.global.error;

import org.springframework.http.HttpStatus;

/** message는 프론트 화면에 그대로 표시되므로 사용자가 읽을 문장으로 쓴다. */
public enum ErrorCode {
    KEY_REUSED(HttpStatus.CONFLICT, "다른 요청에서 사용한 저장 키입니다."),
    INVALID_WORK_TYPE(HttpStatus.BAD_REQUEST, "기본 유형이나 직접 등록한 유형을 선택해 주세요."),
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "입력한 내용을 다시 확인해 주세요."),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."),
    SOCIAL_DISABLED(HttpStatus.SERVICE_UNAVAILABLE, "아직 설정되지 않은 로그인 방식입니다."),
    SOCIAL_INVALID(HttpStatus.BAD_REQUEST, "인증이 만료되었거나 유효하지 않습니다. 다시 시작해 주세요."),
    SOCIAL_FAILED(HttpStatus.BAD_GATEWAY, "소셜 인증을 완료하지 못했습니다. 다시 시도해 주세요."),
    SOCIAL_DUPLICATED(HttpStatus.CONFLICT, "이미 가입된 소셜 계정 또는 이메일입니다."),
    LOGIN_FAILED(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 올바르지 않습니다."),
    INVALID_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED, "로그인이 만료되었습니다. 다시 로그인해 주세요."),
    EMAIL_DUPLICATED(HttpStatus.CONFLICT, "이미 가입된 이메일입니다."),
    WORK_TYPE_DUPLICATED(HttpStatus.CONFLICT, "이미 있는 작업 유형입니다."),
    WORK_TYPE_IN_USE(HttpStatus.CONFLICT, "이 유형을 사용하는 작업이 있어서 삭제할 수 없습니다."),
    WORK_TYPE_NOT_FOUND(HttpStatus.NOT_FOUND, "작업 유형을 찾을 수 없습니다."),
    WORK_NOT_FOUND(HttpStatus.NOT_FOUND, "작업을 찾을 수 없습니다."),
    CHECKPOINT_NOT_FOUND(HttpStatus.NOT_FOUND, "체크포인트를 찾을 수 없습니다."),
    CHECKPOINT_EMPTY(HttpStatus.BAD_REQUEST, "내용을 하나 이상 입력해 주세요."),
    LINK_NOT_FOUND(HttpStatus.NOT_FOUND, "링크를 찾을 수 없습니다."),
    INVALID_ATTACHMENT(HttpStatus.BAD_REQUEST, "5MB 이하의 JPG, PNG 또는 PDF를 선택해 주세요."),
    FILE_NOT_FOUND(HttpStatus.NOT_FOUND, "자료를 찾을 수 없습니다."),
    INVALID_IMAGE(HttpStatus.BAD_REQUEST, "JPG 또는 PNG 이미지를 선택해 주세요."),
    IMAGE_TOO_LARGE(HttpStatus.valueOf(413), "이미지는 5MB 이하여야 합니다."),
    AVATAR_NOT_FOUND(HttpStatus.NOT_FOUND, "이미지를 찾을 수 없습니다."),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "잠시 후 다시 시도해 주세요.");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}
