package com.uqai.banking.domain.exception;

/**
 * Unchecked exception for business rule violations.
 *
 * <p>Carries an {@link ErrorCategory} used by {@link com.uqai.banking.api.advice.GlobalExceptionHandler}
 * to map the error to an appropriate HTTP status code, and a machine-readable error code.</p>
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public class BusinessException extends RuntimeException {

    private final ErrorCategory category;
    private final String code;

    /**
     * Constructs a {@code BusinessException} with the given category, code, and message.
     *
     * @param category the error category used for HTTP status mapping
     * @param code     a machine-readable error code (e.g., {@code "ACCOUNT_NOT_FOUND"})
     * @param message  a human-readable description of the violation
     */
    public BusinessException(ErrorCategory category, String code, String message) {
        super(message);
        this.category = category;
        this.code = code;
    }

    /**
     * Returns the error category associated with this exception.
     *
     * @return the error category
     */
    public ErrorCategory getCategory() {
        return category;
    }

    /**
     * Returns the machine-readable error code associated with this exception.
     *
     * @return the error code string
     */
    public String getCode() {
        return code;
    }
}
