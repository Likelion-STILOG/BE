package com.stilog.be.work;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(example = """
        {"id":1,"name":"발표 준비","type":"과제","goal":"초안 완성","status":"IN_PROGRESS","lastCheckpointAt":null,"lastProgress":null,"next":null}
        """)
public record WorkSummary(
        Long id,
        String name,
        String type,
        String goal,
        WorkStatus status,
        Instant lastCheckpointAt,
        String lastProgress,
        String next
) {

    public static WorkSummary from(Work work) {
        return new WorkSummary(work.getId(), work.getName(), work.getType(), work.getGoal(), work.getStatus(),
                work.getLastCheckpointAt(), work.getLastProgress(), work.getNextAction());
    }
}
