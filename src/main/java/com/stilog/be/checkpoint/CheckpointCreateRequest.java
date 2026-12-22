package com.stilog.be.checkpoint;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** 모든 항목은 선택이지만, 전부 비어 있으면 저장하지 않는다. */
@Schema(example = """
        {"kind":"QUICK","progress":"목차 작성"}
        """)
public record CheckpointCreateRequest(
        @NotNull(message = "기록 깊이를 선택해 주세요.")
        CheckpointKind kind,

        @Size(max = 2000, message = "진행 상황은 2000자 이하여야 합니다.")
        String progress,

        @Size(max = 2000, message = "생각/메모는 2000자 이하여야 합니다.")
        String thought,

        @Size(max = 2000, message = "미결 결정은 2000자 이하여야 합니다.")
        String decision,

        @Size(max = 2000, message = "다음 행동은 2000자 이하여야 합니다.")
        String next,

        @Size(max = 2000, message = "메모는 2000자 이하여야 합니다.")
        String memo
) {
}
