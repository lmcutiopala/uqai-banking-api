package com.uqai.banking.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.uqai.banking.application.port.out.ExchangeRateClient;
import com.uqai.banking.application.port.out.ExchangeRateQuote;

class ExchangeServiceTest {

    @Test
    void shouldConvertForeignAmountToUsd() {
        ExchangeRateClient client = fromCurrency -> new ExchangeRateQuote(new BigDecimal("1.0800"), LocalDate.of(2026, 3, 12),
                "Frankfurter");
        ExchangeService exchangeService = new ExchangeService(client);

        var response = exchangeService.convertToUsd(new BigDecimal("100.00"), "eur");

        assertThat(response.fromCurrency()).isEqualTo("EUR");
        assertThat(response.rate()).isEqualByComparingTo("1.0800");
        assertThat(response.convertedAmount()).isEqualByComparingTo("108.0000");
    }

    @Test
    void shouldKeepUsdAmountWhenRateIsOne() {
        ExchangeRateClient client = fromCurrency -> new ExchangeRateQuote(new BigDecimal("1.0000"), LocalDate.of(2026, 3, 12),
                "Frankfurter");
        ExchangeService exchangeService = new ExchangeService(client);

        var response = exchangeService.convertToUsd(new BigDecimal("42.1250"), "USD");

        assertThat(response.convertedAmount()).isEqualByComparingTo("42.1250");
        assertThat(response.toCurrency()).isEqualTo("USD");
    }
}
