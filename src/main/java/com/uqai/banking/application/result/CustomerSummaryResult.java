package com.uqai.banking.application.result;

import java.util.List;

/**
 * Aggregated financial summary for a customer, including all their accounts.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public record CustomerSummaryResult(
        Long customerId,
        String customerName,
        List<AccountSummaryItem> accounts) {}
