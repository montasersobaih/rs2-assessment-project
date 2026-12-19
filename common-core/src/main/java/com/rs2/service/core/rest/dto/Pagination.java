package com.rs2.service.core.rest.dto;

import org.springframework.data.domain.Page;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 01-12-2026
 * @since 1.0.0
 */

public record Pagination(
        int page,
        int pageSize,
        long totalItems,
        int totalPages
) {

    public static <T> Pagination from(Page<T> page) {
        return new Pagination(
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}
