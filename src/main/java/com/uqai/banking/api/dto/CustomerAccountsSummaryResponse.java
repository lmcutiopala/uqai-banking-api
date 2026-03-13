package com.uqai.banking.api.dto;

import java.util.List;

/**
 * Response record with a customer's full accounts summary.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public record CustomerAccountsSummaryResponse(
        Long customerId,
        String customerName,
        List<CustomerAccountSummaryItemResponse> accounts) {
}
