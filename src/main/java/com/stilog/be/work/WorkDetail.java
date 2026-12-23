package com.stilog.be.work;

import com.stilog.be.checkpoint.CheckpointResponse;
import com.stilog.be.checkpoint.CheckpointSummary;
import java.time.Instant;
import java.util.List;

/** 체크포인트가 없으면 recentCheckpoint는 null, previousCheckpoints는 빈 목록이다. */
public record WorkDetail(
        Long id,
        String name,
        String type,
        String goal,
        WorkStatus status,
        Instant createdAt,
        CheckpointResponse recentCheckpoint,
        List<CheckpointSummary> previousCheckpoints
) {
}
