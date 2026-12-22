package com.stilog.be.checkpoint;

import jakarta.validation.constraints.Size;

/** 채울 항목만 보낸다. 보내지 않았거나 비어 있는 항목은 그대로 둔다. */
public record CheckpointUpdateRequest(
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
