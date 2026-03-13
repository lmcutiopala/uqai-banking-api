package com.uqai.banking.application.port.out;

/**
 * Value object representing a persisted idempotency record retrieved from the store.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public record StoredIdempotencyRecord(String requestHash, int responseStatus, String responseBody) {}
