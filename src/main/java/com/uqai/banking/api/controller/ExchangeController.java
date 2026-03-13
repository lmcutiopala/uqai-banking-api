package com.uqai.banking.api.controller;

import com.uqai.banking.api.dto.ExchangeConversionResponse;
import com.uqai.banking.application.result.ExchangeResult;
import com.uqai.banking.application.service.ExchangeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * HTTP entry point for currency exchange conversion operations.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
@Tag(name = "Exchange")
@Validated
@RestController
@RequestMapping("/api/exchange")
public class ExchangeController {

    private final ExchangeService exchangeService;

    /**
     * Constructs an {@code ExchangeController} with the required service dependency.
     *
     * @param exchangeService the service handling exchange rate conversions
     */
    public ExchangeController(ExchangeService exchangeService) {
        this.exchangeService = exchangeService;
    }

    /**
     * Converts a given amount from the specified currency to USD.
     *
     * @param amount       the monetary amount to convert
     * @param fromCurrency the ISO 4217 currency code to convert from
     * @return the conversion result including the applied rate and converted amount
     */
    @Operation(summary = "Convert a currency amount to USD")
    @GetMapping("/convert-to-usd")
    public ExchangeConversionResponse convertToUsd(
            @RequestParam @DecimalMin(value = "0.0001") @Digits(integer = 15, fraction = 4) BigDecimal amount,
            @RequestParam("from") @NotBlank @Size(min = 3, max = 3) String fromCurrency) {
        ExchangeResult result = exchangeService.convertToUsd(amount, fromCurrency);
        return new ExchangeConversionResponse(result.originalAmount(), result.fromCurrency(),
                result.toCurrency(), result.rate(), result.convertedAmount(),
                result.rateDate(), result.provider());
    }
}
