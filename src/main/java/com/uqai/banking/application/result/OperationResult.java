package com.uqai.banking.application.result;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Result of a deposit or withdrawal operation.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public record OperationResult(
        String operationId,
        String accountNumber,
        BigDecimal amount,
        BigDecimal balance,
        String movementType,
        String description,
        OffsetDateTime processedAt) {}
