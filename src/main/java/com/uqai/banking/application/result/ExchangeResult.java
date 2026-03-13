package com.uqai.banking.application.result;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Result of a currency exchange rate conversion operation.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public record ExchangeResult(
        BigDecimal originalAmount,
        String fromCurrency,
        String toCurrency,
        BigDecimal rate,
        BigDecimal convertedAmount,
        LocalDate rateDate,
        String provider) {}
