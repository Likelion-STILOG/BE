package com.stilog.be.link;

import com.stilog.be.global.security.LoginUserId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "링크")
@RestController
public class LinkController {

    private final LinkService linkService;

    public LinkController(LinkService linkService) {
        this.linkService = linkService;
    }

    @Operation(summary = "링크 목록", description = "category는 WORK(작업) 또는 REFERENCE(자료)입니다.")
    @GetMapping("/api/works/{workId}/links")
    public List<LinkResponse> getAll(@LoginUserId Long userId, @PathVariable Long workId) {
        return linkService.getAll(userId, workId);
    }

    @Operation(summary = "링크 추가")
    @PostMapping("/api/works/{workId}/links")
    @ResponseStatus(HttpStatus.CREATED)
    public LinkResponse create(@LoginUserId Long userId, @PathVariable Long workId,
                               @Valid @RequestBody LinkRequest request) {
        return linkService.create(userId, workId, request);
    }

    @Operation(summary = "링크 수정", description = "세 항목을 모두 보내 주세요.")
    @PatchMapping("/api/links/{linkId}")
    public LinkResponse update(@LoginUserId Long userId, @PathVariable Long linkId,
                               @Valid @RequestBody LinkRequest request) {
        return linkService.update(userId, linkId, request);
    }

    @Operation(summary = "링크 삭제")
    @DeleteMapping("/api/links/{linkId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@LoginUserId Long userId, @PathVariable Long linkId) {
        linkService.delete(userId, linkId);
    }
}
