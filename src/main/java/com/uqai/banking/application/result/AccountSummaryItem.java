package com.uqai.banking.application.result;

import java.math.BigDecimal;

/**
 * Summary data for a single account within a customer view.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public record AccountSummaryItem(
        String accountNumber,
        String accountType,
        BigDecimal balance,
        String currency) {}
