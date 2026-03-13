package com.uqai.banking.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Response record for currency conversion results.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public record ExchangeConversionResponse(
        BigDecimal originalAmount,
        String fromCurrency,
        String toCurrency,
        BigDecimal rate,
        BigDecimal convertedAmount,
        LocalDate rateDate,
        String provider) {
}
