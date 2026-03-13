package com.uqai.banking.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * Configures the Spring {@link RestClient} bean used for external HTTP calls.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
@Configuration
public class RestClientConfig {

    /**
     * Creates a {@link RestClient} pre-configured with the exchange provider base URL.
     *
     * @param builder  the auto-configured {@link RestClient.Builder}
     * @param baseUrl  the base URL for the exchange rate provider (default: {@code https://api.frankfurter.app})
     * @return the configured {@link RestClient} instance
     */
    @Bean
    public RestClient restClient(RestClient.Builder builder,
            @Value("${banking.exchange.base-url:https://api.frankfurter.app}") String baseUrl) {
        return builder
                .baseUrl(baseUrl)
                .build();
    }
}
