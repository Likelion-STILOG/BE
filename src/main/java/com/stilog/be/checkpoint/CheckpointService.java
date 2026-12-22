package com.stilog.be.checkpoint;

import com.stilog.be.global.CreationKey;
import com.stilog.be.global.error.ApiException;
import com.stilog.be.global.error.ErrorCode;
import com.stilog.be.global.page.PageResponse;
import com.stilog.be.work.Work;
import com.stilog.be.work.WorkService;
import com.stilog.be.work.WorkRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.stream.Stream;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CheckpointService {

    private final CheckpointRepository checkpointRepository;
    private final WorkService workService;

    private final WorkRepository workRepository;

    public CheckpointService(CheckpointRepository checkpointRepository, WorkService workService, WorkRepository workRepository) {
        this.workRepository = workRepository;
        this.checkpointRepository = checkpointRepository;
        this.workService = workService;
    }

    @Transactional(readOnly = true)
    public PageResponse<CheckpointSummary> getHistory(Long userId, Long workId, int page, int size) {
        workService.getWork(userId, workId);
        return PageResponse.of(
                checkpointRepository.findPageByWorkId(workId, PageResponse.request(page, size)),
                CheckpointSummary::from);
    }

    @Transactional
    public CheckpointResponse create(Long userId, Long workId, String key, CheckpointCreateRequest request) {
        CreationKey stamp = CreationKey.of(key, request);
        // 부모 행을 먼저 잠가 동시에 도착한 재시도도 첫 저장이 끝난 뒤 조회한다.
        Work work = workRepository.lockOwned(workId, userId)
                .orElseThrow(() -> new ApiException(ErrorCode.WORK_NOT_FOUND));
        if (stamp != null) {
            var existing = checkpointRepository.findByWorkIdAndCreationKeyKeyHash(workId, stamp.keyHash());
            if (existing.isPresent()) {
                stamp.verify(existing.get().getCreationKey());
                return CheckpointResponse.from(existing.get());
            }
        }
        String progress = blankToNull(request.progress());
        String thought = blankToNull(request.thought());
        String decision = blankToNull(request.decision());
        String next = blankToNull(request.next());
        String memo = blankToNull(request.memo());
        requireAny(progress, thought, decision, next, memo);

        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        Checkpoint checkpoint = new Checkpoint(work, request.kind(), progress, thought, decision, next, memo, now);
        checkpoint.setCreationKey(stamp);
        checkpointRepository.save(checkpoint);
        work.recordCheckpoint(now);
        work.changeLatestContext(progress, next);
        return CheckpointResponse.from(checkpoint);
    }

    @Transactional(readOnly = true)
    public CheckpointResponse get(Long userId, Long checkpointId) {
        return CheckpointResponse.from(find(userId, checkpointId));
    }

    /** 비워 둔 항목을 나중에 채운다. 저장 시각과 작업 순서는 바뀌지 않는다. */
    @Transactional
    public CheckpointResponse update(Long userId, Long checkpointId, CheckpointUpdateRequest request) {
        Checkpoint checkpoint = find(userId, checkpointId);
        String progress = blankToNull(request.progress());
        String thought = blankToNull(request.thought());
        String decision = blankToNull(request.decision());
        String next = blankToNull(request.next());
        String memo = blankToNull(request.memo());
        requireAny(progress, thought, decision, next, memo);

        checkpoint.fill(progress, thought, decision, next, memo);
        Work work = checkpoint.getWork();
        if (isLatest(checkpoint, work)) {
            work.changeLatestContext(checkpoint.getProgress(), checkpoint.getNextAction());
        }
        return CheckpointResponse.from(checkpoint);
    }

    private boolean isLatest(Checkpoint checkpoint, Work work) {
        return checkpointRepository.findPageByWorkId(work.getId(), PageRequest.of(0, 1)).stream()
                .anyMatch(latest -> latest.getId().equals(checkpoint.getId()));
    }

    private Checkpoint find(Long userId, Long checkpointId) {
        return checkpointRepository.findByIdAndUserId(checkpointId, userId)
                .orElseThrow(() -> new ApiException(ErrorCode.CHECKPOINT_NOT_FOUND));
    }

    private static void requireAny(String... values) {
        if (Stream.of(values).allMatch(Objects::isNull)) {
            throw new ApiException(ErrorCode.CHECKPOINT_EMPTY);
        }
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
