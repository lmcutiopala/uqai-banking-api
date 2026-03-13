package com.uqai.banking.api.dto;

import java.time.OffsetDateTime;

/**
 * Standardized error response record returned by the global exception handler.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public record ErrorResponse(
        OffsetDateTime timestamp,
        int status,
        String code,
        String message,
        String path,
        String requestId) {
}
