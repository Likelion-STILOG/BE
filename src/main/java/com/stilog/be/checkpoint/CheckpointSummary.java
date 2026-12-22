package com.stilog.be.checkpoint;

import java.time.Instant;

public record CheckpointSummary(Long id, CheckpointKind kind, String progress, Instant createdAt) {

    public static CheckpointSummary from(Checkpoint checkpoint) {
        return new CheckpointSummary(checkpoint.getId(), checkpoint.getKind(), checkpoint.getProgress(),
                checkpoint.getCreatedAt());
    }
}
