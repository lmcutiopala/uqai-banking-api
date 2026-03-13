package com.uqai.banking.api.dto;

import java.util.List;

/**
 * Generic paginated response wrapper used across list endpoints.
 *
 * @param <T> the type of items in the page
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean hasNext) {
}
