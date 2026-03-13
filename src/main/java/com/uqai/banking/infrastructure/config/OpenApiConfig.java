package com.uqai.banking.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

/**
 * Configures the springdoc OpenAPI metadata for the Banking API.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
@Configuration
public class OpenApiConfig {

	/**
	 * Produces the {@link OpenAPI} bean with Banking API title, version, and contact information.
	 *
	 * @return the configured {@link OpenAPI} instance
	 */
	@Bean
	public OpenAPI bankingOpenApi() {
		return new OpenAPI()
				.info(new Info()
						.title("Banking API")
						.description("REST API for accounts, movements, and banking operations.")
						.version("v1")
						.contact(new Contact().name("UQAI Banking")));
	}
}
