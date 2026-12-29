package com.store.catalog.product.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/** A stable JSON shape for one page of results. */
public record PagedResult<T>(List<T> items, int pageNo, int pageSize, long totalItems,
                             int totalPages, boolean hasNext) {

    public static <T> PagedResult<T> of(Page<T> page) {
        return new PagedResult<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages(), page.hasNext());
    }
}
