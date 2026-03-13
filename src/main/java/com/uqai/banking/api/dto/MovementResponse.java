package com.uqai.banking.api.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Response record representing a single account movement.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public record MovementResponse(
        Long id,
        String movementType,
        String direction,
        BigDecimal amount,
        String description,
        String operationId,
        Long relatedAccountId,
        OffsetDateTime createdAt) {
}
