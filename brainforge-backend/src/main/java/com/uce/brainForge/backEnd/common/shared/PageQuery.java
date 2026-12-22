package com.uce.brainForge.backEnd.common.shared;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;

public record PageQuery(int page, int size) {

    public static final int DEFAULT_PAGE = 0;
    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 100;

    public PageQuery {
        if (page < 0) {
            throw new BusinessRuleException("INVALID_PAGINATION", "Page index must be >= 0");
        }
        if (size < 1 || size > MAX_SIZE) {
            throw new BusinessRuleException("INVALID_PAGINATION", "Page size must be between 1 and " + MAX_SIZE);
        }
    }

    public static PageQuery of(Integer page, Integer size) {
        int resolvedPage = page != null ? page : DEFAULT_PAGE;
        int resolvedSize = size != null ? size : DEFAULT_SIZE;
        return new PageQuery(resolvedPage, resolvedSize);
    }
}
