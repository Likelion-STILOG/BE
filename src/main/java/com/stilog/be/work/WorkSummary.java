package com.stilog.be.work;

import java.time.Instant;

public record WorkSummary(
        Long id,
        String name,
        String type,
        String goal,
        Instant lastCheckpointAt,
        String lastProgress,
        String next
) {

    public static WorkSummary from(Work work) {
        return new WorkSummary(work.getId(), work.getName(), work.getType(), work.getGoal(),
                work.getLastCheckpointAt(), work.getLastProgress(), work.getNextAction());
    }
}
