package com.uqai.banking.api.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request record for fund transfer operations between accounts.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public record TransferRequest(
        @NotBlank @Size(max = 30) String sourceAccountNumber,
        @NotBlank @Size(max = 30) String targetAccountNumber,
        @NotNull @DecimalMin(value = "0.0001") @Digits(integer = 15, fraction = 4) BigDecimal amount,
        @NotBlank @Size(max = 255) String description) {
}
