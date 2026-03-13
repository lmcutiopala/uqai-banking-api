package com.uqai.banking.api.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request record for deposit and withdrawal operations.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public record MonetaryOperationRequest(
        @NotNull @DecimalMin(value = "0.0001") @Digits(integer = 15, fraction = 4) BigDecimal amount,
        @NotBlank @Size(max = 255) String description) {
}
