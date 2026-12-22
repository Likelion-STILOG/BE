package com.stilog.be.global;

import com.stilog.be.global.error.ApiException;
import com.stilog.be.global.error.ErrorCode;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import tools.jackson.databind.json.JsonMapper;

@Embeddable
public record CreationKey(
        @Column(name = "request_key", length = 64) String keyHash,
        @Column(name = "request_hash", length = 64) String bodyHash) {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    public static CreationKey of(String key, Object body) {
        if (key == null) {
            return null;
        }
        if (!key.matches("[A-Za-z0-9._:-]{1,128}")) {
            throw new ApiException(ErrorCode.INVALID_INPUT);
        }
        return new CreationKey(hash(key), hash(body));
    }

    public void verify(CreationKey original) {
        if (!equals(original)) {
            throw new ApiException(ErrorCode.KEY_REUSED);
        }
    }

    private static String hash(Object value) {
        try {
            byte[] bytes = JSON.writeValueAsBytes(value);
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
