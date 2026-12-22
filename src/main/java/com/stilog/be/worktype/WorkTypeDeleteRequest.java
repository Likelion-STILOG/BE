package com.stilog.be.worktype;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.Set;

public record WorkTypeDeleteRequest(
        @Schema(example = "[2, 5]")
        @NotEmpty(message = "삭제할 유형을 선택해 주세요.")
        Set<@NotNull @Positive Long> ids
) {
}
