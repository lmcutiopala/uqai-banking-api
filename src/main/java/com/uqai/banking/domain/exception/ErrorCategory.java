package com.uqai.banking.domain.exception;

/**
 * Categorizes business exceptions to enable consistent mapping to HTTP status codes.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public enum ErrorCategory {
    VALIDATION,
    BUSINESS_RULE,
    NOT_FOUND,
    CONFLICT,
    UPSTREAM_FAILURE
}
