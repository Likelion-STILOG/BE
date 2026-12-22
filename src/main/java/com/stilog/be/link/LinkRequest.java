package com.stilog.be.link;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LinkRequest(
        @NotBlank(message = "링크 이름을 입력해 주세요.")
        @Size(max = 100, message = "링크 이름은 100자 이하여야 합니다.")
        String name,

        @LinkUrl
        String url,

        @NotNull(message = "링크 분류를 선택해 주세요.")
        LinkCategory category
) {
}
