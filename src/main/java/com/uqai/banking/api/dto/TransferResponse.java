package com.uqai.banking.api.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Response record for fund transfer operations.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public record TransferResponse(
        String operationId,
        String sourceAccountNumber,
        String targetAccountNumber,
        BigDecimal amount,
        BigDecimal sourceBalance,
        BigDecimal targetBalance,
        String description,
        OffsetDateTime processedAt) {
}
