package com.uqai.banking.application.service;

import com.uqai.banking.application.port.out.ExchangeRateClient;
import com.uqai.banking.application.port.out.ExchangeRateQuote;
import com.uqai.banking.application.result.ExchangeResult;
import com.uqai.banking.domain.util.MoneyUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * Application service that converts a currency amount to USD via the exchange rate port.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
@Service
public class ExchangeService {

    private final ExchangeRateClient exchangeRateClient;

    /**
     * Constructs an {@code ExchangeService} with the required exchange rate client.
     *
     * @param exchangeRateClient outbound port for fetching exchange rate quotes
     */
    public ExchangeService(ExchangeRateClient exchangeRateClient) {
        this.exchangeRateClient = exchangeRateClient;
    }

    /**
     * Converts the given amount from the source currency to USD using the current exchange rate.
     *
     * @param amount       the monetary amount to convert; must be positive
     * @param fromCurrency the ISO 4217 currency code of the source currency
     * @return an {@link ExchangeResult} with the applied rate, converted amount, date, and provider
     * @throws com.uqai.banking.domain.exception.BusinessException with {@code EXCHANGE_PROVIDER_UNAVAILABLE}
     *         if the external rate provider cannot be reached
     */
    public ExchangeResult convertToUsd(BigDecimal amount, String fromCurrency) {
        BigDecimal normalizedAmount = MoneyUtils.requirePositive(amount);
        String normalizedCurrency = fromCurrency.toUpperCase(Locale.ROOT);
        ExchangeRateQuote quote = exchangeRateClient.getUsdQuote(normalizedCurrency);
        BigDecimal convertedAmount = MoneyUtils.normalize(normalizedAmount.multiply(quote.rate()));
        return new ExchangeResult(normalizedAmount, normalizedCurrency, "USD", quote.rate(),
                convertedAmount, quote.rateDate(), quote.provider());
    }
}
