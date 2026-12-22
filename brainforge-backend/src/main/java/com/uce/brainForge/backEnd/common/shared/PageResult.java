package com.uce.brainForge.backEnd.common.shared;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

public record PageResult<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
    public PageResult {
        content = content == null ? List.of() : Collections.unmodifiableList(new ArrayList<>(content));
    }

    public static <T> PageResult<T> of(List<T> content, int page, int size, long totalElements) {
        int totalPages = size <= 0 ? 0 : (int) Math.ceil((double) totalElements / size);
        boolean first = page <= 0;
        boolean last = totalPages == 0 || page >= totalPages - 1;
        return new PageResult<>(content, page, size, totalElements, totalPages, first, last);
    }

    public <R> PageResult<R> map(Function<T, R> mapper) {
        List<R> mapped = content.stream().map(mapper).toList();
        return new PageResult<>(mapped, page, size, totalElements, totalPages, first, last);
    }
}
