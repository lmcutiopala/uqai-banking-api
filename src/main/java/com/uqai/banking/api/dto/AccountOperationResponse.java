package com.uqai.banking.api.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Response record for deposit and withdrawal operations.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public record AccountOperationResponse(
        String operationId,
        String accountNumber,
        BigDecimal amount,
        BigDecimal balance,
        String movementType,
        String description,
        OffsetDateTime processedAt) {
}
