package com.uqai.banking.api.advice;

import java.time.OffsetDateTime;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.uqai.banking.api.dto.ErrorResponse;
import com.uqai.banking.domain.exception.BusinessException;
import com.uqai.banking.domain.exception.ErrorCategory;
import com.uqai.banking.infrastructure.config.RequestCorrelationFilter;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Global exception handler that maps domain exceptions and validation errors to HTTP error responses.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles {@link BusinessException} by mapping its {@link ErrorCategory} to an HTTP status code.
     *
     * @param exception the thrown business exception
     * @param request   the current HTTP request
     * @return a structured error response with the appropriate status
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException exception, HttpServletRequest request) {
        HttpStatus status = toHttpStatus(exception.getCategory());
        return ResponseEntity.status(status).body(buildErrorResponse(status, exception.getCode(),
                exception.getMessage(), request));
    }

    /**
     * Handles bean validation failures, collecting all field-level error messages.
     *
     * @param exception the validation exception
     * @param request   the current HTTP request
     * @return a 400 Bad Request error response listing all violated constraints
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException exception,
            HttpServletRequest request) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .map(this::formatFieldError)
                .collect(Collectors.joining(", "));
        return ResponseEntity.badRequest().body(buildErrorResponse(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", message,
                request));
    }

    /**
     * Handles missing required request headers, with special handling for the Idempotency-Key header.
     *
     * @param exception the missing header exception
     * @param request   the current HTTP request
     * @return a 400 Bad Request error response
     */
    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ErrorResponse> handleMissingHeader(MissingRequestHeaderException exception,
            HttpServletRequest request) {
        String code = "Idempotency-Key".equalsIgnoreCase(exception.getHeaderName()) ? "IDEMPOTENCY_KEY_REQUIRED"
                : "VALIDATION_ERROR";
        String message = "Idempotency-Key".equalsIgnoreCase(exception.getHeaderName())
                ? "The Idempotency-Key header is required"
                : exception.getMessage();
        return ResponseEntity.badRequest().body(buildErrorResponse(HttpStatus.BAD_REQUEST, code, message, request));
    }

    private HttpStatus toHttpStatus(ErrorCategory category) {
        return switch (category) {
            case VALIDATION -> HttpStatus.BAD_REQUEST;
            case BUSINESS_RULE -> HttpStatus.UNPROCESSABLE_ENTITY;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case CONFLICT -> HttpStatus.CONFLICT;
            case UPSTREAM_FAILURE -> HttpStatus.BAD_GATEWAY;
        };
    }

    private ErrorResponse buildErrorResponse(HttpStatus status, String code, String message, HttpServletRequest request) {
        return new ErrorResponse(OffsetDateTime.now(), status.value(), code, message, request.getRequestURI(),
                (String) request.getAttribute(RequestCorrelationFilter.REQUEST_ID_ATTRIBUTE));
    }

    private String formatFieldError(FieldError fieldError) {
        return fieldError.getField() + " " + fieldError.getDefaultMessage();
    }
}
