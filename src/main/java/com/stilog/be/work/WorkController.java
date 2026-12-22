package com.stilog.be.work;

import com.stilog.be.global.page.PageResponse;
import com.stilog.be.global.security.LoginUserId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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

    @Operation(summary = "작업 등록", description = "links는 생략할 수 있고, 넣으면 '작업' 분류로 저장됩니다.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WorkSummary create(@LoginUserId Long userId, @Valid @RequestBody WorkCreateRequest request) {
        return workService.create(userId, request);
    }
}
