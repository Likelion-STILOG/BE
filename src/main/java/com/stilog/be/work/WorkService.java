package com.stilog.be.work;

import com.stilog.be.checkpoint.Checkpoint;
import com.stilog.be.checkpoint.CheckpointRepository;
import com.stilog.be.checkpoint.CheckpointResponse;
import com.stilog.be.checkpoint.CheckpointSummary;
import com.stilog.be.global.CreationKey;
import com.stilog.be.global.error.ApiException;
import com.stilog.be.global.error.ErrorCode;
import com.stilog.be.global.page.PageResponse;
import com.stilog.be.link.Link;
import com.stilog.be.link.LinkCategory;
import com.stilog.be.link.LinkRepository;
import com.stilog.be.user.UserService;
import com.stilog.be.worktype.WorkTypeService;
import com.stilog.be.user.User;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkService {

    private static final int RECENT_WORKS = 3;
    /** 상세 화면에는 최근 체크포인트 1개와 이전 기록 2개를 보여준다. */
    private static final int DETAIL_CHECKPOINTS = 3;

    private final AttachmentRepository attachments;
    private final WorkRepository workRepository;
    private final CheckpointRepository checkpointRepository;
    private final LinkRepository linkRepository;
    private final UserService userService;

    private final WorkTypeService workTypeService;

    public WorkService(WorkRepository workRepository, CheckpointRepository checkpointRepository,
                       LinkRepository linkRepository, UserService userService, WorkTypeService workTypeService,
                       AttachmentRepository attachments) {
        this.workTypeService = workTypeService;
        this.attachments = attachments;
        this.workRepository = workRepository;
        this.checkpointRepository = checkpointRepository;
        this.linkRepository = linkRepository;
        this.userService = userService;
    }

    /** 다른 사람의 작업은 없는 작업과 똑같이 404로 응답한다. */
    @Transactional(readOnly = true)
    public Work getWork(Long userId, Long workId) {
        return workRepository.findByIdAndUserId(workId, userId)
                .orElseThrow(() -> new ApiException(ErrorCode.WORK_NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public PageResponse<WorkSummary> getWorks(Long userId, int page, int size) {
        return PageResponse.of(
                workRepository.findPageByUserId(userId, PageResponse.request(page, size)), WorkSummary::from);
    }

    @Transactional(readOnly = true)
    public List<WorkSummary> getRecentWorks(Long userId) {
        return workRepository.findPageByUserId(userId, PageRequest.of(0, RECENT_WORKS)).stream()
                .map(WorkSummary::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public WorkDetail getDetail(Long userId, Long workId) {
        Work work = getWork(userId, workId);
        List<Checkpoint> latest = checkpointRepository
                .findPageByWorkId(workId, PageRequest.of(0, DETAIL_CHECKPOINTS))
                .getContent();
        CheckpointResponse recent = latest.isEmpty() ? null : CheckpointResponse.from(latest.get(0));
        List<CheckpointSummary> previous = latest.stream().skip(1).map(CheckpointSummary::from).toList();
        return new WorkDetail(work.getId(), work.getName(), work.getType(), work.getGoal(), work.getStatus(),
                work.getCreatedAt(), recent, previous);
    }

    @Transactional
    public WorkSummary update(Long userId, Long workId, WorkUpdateRequest request) {
        if (request.invalid()) throw new ApiException(ErrorCode.INVALID_INPUT);
        userService.lockUser(userId);
        Work work = lockOwned(userId, workId);
        if (request.type() != null) workTypeService.validateType(userId, request.type().trim());
        work.update(request);
        return WorkSummary.from(work);
    }

    public Work lockOwned(Long userId, Long workId) {
        return workRepository.lockOwned(workId, userId)
                .orElseThrow(() -> new ApiException(ErrorCode.WORK_NOT_FOUND));
    }

    @Transactional
    public void delete(Long userId, Long workId) {
        userService.lockUser(userId);
        Work work = lockOwned(userId, workId);
        checkpointRepository.deleteByWorkId(workId);
        linkRepository.deleteByWorkId(workId);
        attachments.deleteByWorkId(workId);
        workRepository.delete(work);
    }

    @Transactional
    public WorkSummary create(Long userId, String key, WorkCreateRequest request) {
        CreationKey stamp = CreationKey.of(key, request);
        // 부모 행을 먼저 잠가 동시에 도착한 재시도도 첫 저장이 끝난 뒤 조회한다.
        User user = userService.lockUser(userId);
        if (stamp != null) {
            var existing = workRepository.findByUserIdAndCreationKeyKeyHash(userId, stamp.keyHash());
            if (existing.isPresent()) {
                stamp.verify(existing.get().getCreationKey());
                return WorkSummary.from(existing.get());
            }
        }
        workTypeService.validateType(userId, request.type().trim());
        Work work = new Work(user, request.name().trim(),
                request.type().trim(), request.goal().trim(), Instant.now().truncatedTo(ChronoUnit.MICROS));
        work.setCreationKey(stamp);
        workRepository.save(work);
        if (request.links() != null) {
            linkRepository.saveAll(request.links().stream()
                    .map(link -> new Link(work, link.name().trim(), link.url(), LinkCategory.WORK))
                    .toList());
        }
        return WorkSummary.from(work);
    }
}
