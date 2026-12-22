package com.stilog.be.worktype;

import com.stilog.be.global.security.LoginUserId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "커스텀 작업 유형")
@RestController
@RequestMapping("/api/work-types")
public class WorkTypeController {

    private final WorkTypeService workTypeService;

    public WorkTypeController(WorkTypeService workTypeService) {
        this.workTypeService = workTypeService;
    }

    @Operation(summary = "직군별 기본 유형 목록", description = "내 직군이 맨 앞에 옵니다. 나머지는 '작업 더보기'에 사용합니다.")
    @GetMapping("/defaults")
    public List<DefaultWorkTypeGroup> getDefaults(@LoginUserId Long userId) {
        return workTypeService.getDefaults(userId);
    }

    @Operation(summary = "내 커스텀 유형 목록", description = "기본 유형은 포함하지 않습니다.")
    @GetMapping
    public List<WorkTypeResponse> getAll(@LoginUserId Long userId) {
        return workTypeService.getAll(userId);
    }

    @Operation(summary = "커스텀 유형 추가")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WorkTypeResponse create(@LoginUserId Long userId, @Valid @RequestBody WorkTypeCreateRequest request) {
        return workTypeService.create(userId, request);
    }

    @Operation(summary = "커스텀 유형 삭제", description = "이 유형을 쓰는 작업이 있으면 409를 돌려줍니다.")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@LoginUserId Long userId, @PathVariable Long id) {
        workTypeService.delete(userId, id);
    }
}
