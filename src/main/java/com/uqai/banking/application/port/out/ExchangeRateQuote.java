package com.uqai.banking.application.port.out;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Value object representing an exchange rate quote returned by an external provider.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public record ExchangeRateQuote(BigDecimal rate, LocalDate rateDate, String provider) {
}
