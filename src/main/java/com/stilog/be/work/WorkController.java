package com.stilog.be.work;

import com.stilog.be.global.page.PageResponse;
import com.stilog.be.global.security.LoginUserId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.web.bind.annotation.RequestHeader;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "작업")
@RestController
@RequestMapping("/api/works")
public class WorkController {

    private final WorkService workService;

    public WorkController(WorkService workService) {
        this.workService = workService;
    }

    @Operation(summary = "작업 목록", description = "등록하거나 체크포인트를 남긴 최신순입니다. page는 1부터, size는 기본 10개입니다.")
    @GetMapping
    public PageResponse<WorkSummary> getWorks(@LoginUserId Long userId,
                                              @RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = PageResponse.DEFAULT_SIZE) int size) {
        return workService.getWorks(userId, page, size);
    }

    @Operation(summary = "홈 화면의 최근 작업", description = "최대 3개입니다.")
    @GetMapping("/recent")
    public List<WorkSummary> getRecentWorks(@LoginUserId Long userId) {
        return workService.getRecentWorks(userId);
    }

    @Operation(summary = "작업 상세", description = "최근 체크포인트 1개와 그 이전 기록 2개를 함께 돌려줍니다.")
    @GetMapping("/{workId}")
    public WorkDetail getDetail(@LoginUserId Long userId, @PathVariable Long workId) {
        return workService.getDetail(userId, workId);
    }

    @Operation(summary = "작업 수정 및 상태 변경", description = "변경할 필드만 전송합니다. 링크는 별도 API로 관리합니다.")
    @org.springframework.web.bind.annotation.PatchMapping("/{workId}")
    public WorkSummary update(@LoginUserId Long userId, @PathVariable Long workId,
                              @Valid @RequestBody WorkUpdateRequest request) {
        return workService.update(userId, workId, request);
    }

    @Operation(summary = "작업과 연결된 기록, 링크, 파일 삭제", description = "커스텀 유형은 유지합니다.")
    @org.springframework.web.bind.annotation.DeleteMapping("/{workId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@LoginUserId Long userId, @PathVariable Long workId) {
        workService.delete(userId, workId);
    }

    @Operation(summary = "작업 등록", description = "기본 유형이나 내 커스텀 유형만 가능합니다. links는 선택이며 작업 분류로 저장됩니다. 동일 키와 본문은 기존 리소스를 반환합니다(201). 본문이 다르면 409입니다.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WorkSummary create(@LoginUserId Long userId,
            @Parameter(description = "새 저장마다 고유 키(영문, 숫자, . _ : - 조합 1~128자)를 만들고 재시도에는 같은 키를 사용합니다. 생략하면 중복 방지 없음.", example = "save-123")
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @Valid @RequestBody WorkCreateRequest request) {
        return workService.create(userId, key, request);
    }
}
