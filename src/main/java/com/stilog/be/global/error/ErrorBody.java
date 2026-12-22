package com.stilog.be.global.error;

public record ErrorBody(String code, String message) {

    public static ErrorBody of(ErrorCode errorCode) {
        return new ErrorBody(errorCode.name(), errorCode.getMessage());
    }
}
