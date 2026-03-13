package com.uqai.banking.domain.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.uqai.banking.domain.exception.BusinessException;
import com.uqai.banking.domain.exception.ErrorCategory;

/**
 * Utility class for monetary precision operations.
 *
 * <p>All monetary values are stored and computed using {@link java.math.BigDecimal}
 * with 4 decimal places (DECIMAL(19,4) scale) and {@link java.math.RoundingMode#HALF_EVEN}.</p>
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public final class MoneyUtils {

    private static final int SCALE = 4;

    private MoneyUtils() {
    }

    /**
     * Returns a zero monetary value with the standard 4-decimal-place scale.
     *
     * @return {@link java.math.BigDecimal#ZERO} scaled to 4 decimal places
     */
    public static BigDecimal zero() {
        return BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_EVEN);
    }

    /**
     * Scales the given amount to 4 decimal places using HALF_EVEN rounding.
     *
     * @param amount the amount to normalize; must not be {@code null}
     * @return the normalized amount
     * @throws com.uqai.banking.domain.exception.BusinessException with {@code INVALID_AMOUNT} if {@code amount} is {@code null}
     */
    public static BigDecimal normalize(BigDecimal amount) {
        if (amount == null) {
            throw new BusinessException(ErrorCategory.VALIDATION, "INVALID_AMOUNT", "El monto es obligatorio");
        }
        return amount.setScale(SCALE, RoundingMode.HALF_EVEN);
    }

    /**
     * Normalizes the given amount and asserts it is strictly positive.
     *
     * @param amount the amount to validate; must be positive
     * @return the normalized positive amount
     * @throws com.uqai.banking.domain.exception.BusinessException with {@code INVALID_AMOUNT} if not strictly positive
     */
    public static BigDecimal requirePositive(BigDecimal amount) {
        BigDecimal normalized = normalize(amount);
        if (normalized.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCategory.VALIDATION, "INVALID_AMOUNT", "El monto debe ser mayor que cero");
        }
        return normalized;
    }

    /**
     * Creates an {@link com.uqai.banking.domain.exception.BusinessException} indicating insufficient funds.
     *
     * @param accountNumber the account number that lacks sufficient funds
     * @return a ready-to-throw {@code BusinessException} with code {@code INSUFFICIENT_FUNDS}
     */
    public static BusinessException insufficientFunds(String accountNumber) {
        return new BusinessException(ErrorCategory.BUSINESS_RULE, "INSUFFICIENT_FUNDS",
                "La cuenta " + accountNumber + " no tiene fondos suficientes");
    }
}
