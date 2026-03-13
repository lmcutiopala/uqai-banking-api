package com.uqai.banking.application.result;

import java.util.List;

/**
 * Paginated result of account movements returned by the application layer.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public record MovementPageResult(
        List<MovementData> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean hasNext) {}
