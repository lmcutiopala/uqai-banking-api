package com.uqai.banking.application.port.out;

/**
 * Outbound port for retrieving exchange rate quotes from an external provider.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public interface ExchangeRateClient {

    /**
     * Retrieves the current exchange rate from the given currency to USD.
     *
     * @param fromCurrency the ISO 4217 currency code to convert from
     * @return an {@link ExchangeRateQuote} containing the rate, date, and provider name
     * @throws com.uqai.banking.domain.exception.BusinessException with {@code EXCHANGE_PROVIDER_UNAVAILABLE}
     *         if the external provider is unreachable or returns invalid data
     */
    ExchangeRateQuote getUsdQuote(String fromCurrency);
}
