package com.stilog.be.checkpoint;

import java.time.Instant;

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
