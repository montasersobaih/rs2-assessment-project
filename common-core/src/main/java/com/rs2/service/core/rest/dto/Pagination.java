package com.rs2.service.core.rest.dto;

/**
 * <p><b>Project:</b> common-core</p>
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
) {}
