package com.stilog.be.global.page;

import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

/** 목록 응답. page는 1부터 시작한다. */
public record PageResponse<T>(List<T> items, int page, int totalPages, long totalCount) {

    /** 기능명세서 기준 한 페이지 개수. 화면에 따라 size로 바꿀 수 있다. */
    public static final String DEFAULT_SIZE = "10";

    private static final int MAX_PAGE = 100_000;
    private static final int MAX_SIZE = 50;

    public static Pageable request(int page, int size) {
        return PageRequest.of(clamp(page, MAX_PAGE) - 1, clamp(size, MAX_SIZE));
    }

    private static int clamp(int value, int max) {
        return Math.min(Math.max(value, 1), max);
    }

    public static <E, T> PageResponse<T> of(Page<E> page, Function<E, T> mapper) {
        return new PageResponse<>(page.getContent().stream().map(mapper).toList(),
                page.getNumber() + 1, page.getTotalPages(), page.getTotalElements());
    }
}
