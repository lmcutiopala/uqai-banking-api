package com.uqai.banking.api.dto;

import java.math.BigDecimal;

/**
 * Response record for a single account entry within a customer summary.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public record CustomerAccountSummaryItemResponse(
        String accountNumber,
        String accountType,
        BigDecimal balance,
        String currency) {
}
