package com.uqai.banking.application.result;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Result of a fund transfer operation between two accounts.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public record TransferResult(
        String operationId,
        String sourceAccountNumber,
        String targetAccountNumber,
        BigDecimal amount,
        BigDecimal sourceBalance,
        BigDecimal targetBalance,
        String description,
        OffsetDateTime processedAt) {}
