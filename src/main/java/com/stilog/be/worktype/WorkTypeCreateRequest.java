package com.stilog.be.worktype;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record WorkTypeCreateRequest(
        @NotBlank(message = "유형 이름을 입력해 주세요.")
        @Size(max = 30, message = "유형 이름은 30자 이하여야 합니다.")
        String name
) {
}
