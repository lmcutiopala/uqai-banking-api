package com.uqai.banking.infrastructure.external;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.uqai.banking.application.port.out.ExchangeRateClient;
import com.uqai.banking.application.port.out.ExchangeRateQuote;
import com.uqai.banking.domain.exception.BusinessException;
import com.uqai.banking.domain.exception.ErrorCategory;

/**
 * Implements {@link ExchangeRateClient} using the Frankfurter public API.
 *
 * <p>For USD-to-USD conversions a rate of 1.0000 is returned directly without an HTTP call.</p>
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
@Component
public class FrankfurterExchangeRateClient implements ExchangeRateClient {

    private final RestClient restClient;
    private final String providerName;

    /**
     * Constructs a {@code FrankfurterExchangeRateClient} with the required dependencies.
     *
     * @param restClient   the configured REST client pointing to the Frankfurter base URL
     * @param providerName the display name for this provider (default: {@code "Frankfurter"})
     */
    public FrankfurterExchangeRateClient(RestClient restClient,
            @Value("${banking.exchange.provider-name:Frankfurter}") String providerName) {
        this.restClient = restClient;
        this.providerName = providerName;
    }

    /**
     * {@inheritDoc}
     *
     * @throws com.uqai.banking.domain.exception.BusinessException with {@code EXCHANGE_PROVIDER_UNAVAILABLE}
     *         if the Frankfurter API is unreachable or returns an incomplete response
     */
    @Override
    public ExchangeRateQuote getUsdQuote(String fromCurrency) {
        String normalizedCurrency = fromCurrency.toUpperCase(Locale.ROOT);
        if ("USD".equals(normalizedCurrency)) {
            return new ExchangeRateQuote(BigDecimal.ONE.setScale(4), LocalDate.now(), providerName);
        }

        try {
            FrankfurterResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/v1/latest")
                            .queryParam("base", normalizedCurrency)
                            .queryParam("symbols", "USD")
                            .build())
                    .retrieve()
                    .body(FrankfurterResponse.class);
            if (response == null || response.rates() == null || response.rates().get("USD") == null) {
                throw new BusinessException(ErrorCategory.UPSTREAM_FAILURE, "EXCHANGE_PROVIDER_UNAVAILABLE",
                        "No fue posible obtener la tasa de cambio desde el proveedor externo");
            }
            return new ExchangeRateQuote(response.rates().get("USD"), response.date(), providerName);
        } catch (RestClientException exception) {
            throw new BusinessException(ErrorCategory.UPSTREAM_FAILURE, "EXCHANGE_PROVIDER_UNAVAILABLE",
                    "No fue posible obtener la tasa de cambio desde el proveedor externo");
        }
    }

    record FrankfurterResponse(LocalDate date, Map<String, BigDecimal> rates) {
    }
}
