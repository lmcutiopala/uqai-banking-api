package com.uqai.banking.application.result;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Immutable projection of a single account movement returned by the application layer.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public record MovementData(
        Long id,
        String movementType,
        String direction,
        BigDecimal amount,
        String description,
        String operationId,
        Long relatedAccountId,
        OffsetDateTime createdAt) {}
