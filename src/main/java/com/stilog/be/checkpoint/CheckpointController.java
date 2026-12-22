package com.stilog.be.checkpoint;

import com.stilog.be.global.page.PageResponse;
import com.stilog.be.global.security.LoginUserId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.web.bind.annotation.RequestHeader;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "체크포인트")
@RestController
public class CheckpointController {

    private final CheckpointService checkpointService;

    public CheckpointController(CheckpointService checkpointService) {
        this.checkpointService = checkpointService;
    }

    @Operation(summary = "체크포인트 기록 목록", description = "최신순입니다. page는 1부터, size는 기본 10개입니다.")
    @GetMapping("/api/works/{workId}/checkpoints")
    public PageResponse<CheckpointSummary> getHistory(@LoginUserId Long userId, @PathVariable Long workId,
                                                      @RequestParam(defaultValue = "1") int page,
                                                      @RequestParam(defaultValue = PageResponse.DEFAULT_SIZE) int size) {
        return checkpointService.getHistory(userId, workId, page, size);
    }

    @Operation(summary = "체크포인트 저장", description = "모든 항목 중 하나 이상 입력해 주세요. 동일 키와 본문은 기존 리소스를 반환합니다(201). 본문이 다르면 409입니다.")
    @PostMapping("/api/works/{workId}/checkpoints")
    @ResponseStatus(HttpStatus.CREATED)
    public CheckpointResponse create(@LoginUserId Long userId, @PathVariable Long workId,

            @Parameter(description = "새 저장마다 고유 키(영문, 숫자, . _ : - 조합 1~128자)를 만들고 재시도에는 같은 키를 사용합니다. 생략하면 중복 방지 없음.", example = "save-123")
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @Valid @RequestBody CheckpointCreateRequest request) {
        return checkpointService.create(userId, workId, key, request);
    }

    @Operation(summary = "체크포인트 상세", description = "기록하지 않은 항목은 null입니다.")
    @GetMapping("/api/checkpoints/{checkpointId}")
    public CheckpointResponse get(@LoginUserId Long userId, @PathVariable Long checkpointId) {
        return checkpointService.get(userId, checkpointId);
    }

    @Operation(summary = "비워 둔 항목 작성", description = "채울 항목만 보내 주세요. 나머지는 그대로 유지됩니다.")
    @PatchMapping("/api/checkpoints/{checkpointId}")
    public CheckpointResponse update(@LoginUserId Long userId, @PathVariable Long checkpointId,
                                     @Valid @RequestBody CheckpointUpdateRequest request) {
        return checkpointService.update(userId, checkpointId, request);
    }
}
