package com.stilog.be.checkpoint;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(example = """
        {"id":10,"kind":"QUICK","progress":"목차 작성","thought":null,"decision":null,"next":null,"memo":null,"createdAt":"2026-12-22T11:00:00Z"}
        """)
public record CheckpointResponse(
        Long id,
        CheckpointKind kind,
        String progress,
        String thought,
        String decision,
        String next,
        String memo,
        Instant createdAt
) {

    public static CheckpointResponse from(Checkpoint checkpoint) {
        return new CheckpointResponse(checkpoint.getId(), checkpoint.getKind(), checkpoint.getProgress(),
                checkpoint.getThought(), checkpoint.getDecision(), checkpoint.getNextAction(),
                checkpoint.getMemo(), checkpoint.getCreatedAt());
    }
}
