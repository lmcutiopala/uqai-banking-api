package com.uqai.banking.application.port.out;

import java.util.Optional;

/**
 * Outbound port for idempotency record persistence operations.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public interface IdempotencyRepositoryPort {

    /**
     * Looks up a previously stored idempotency record by scope key and idempotency key.
     *
     * @param scopeKey       the operation scope (e.g., {@code "deposit:ACC-001"})
     * @param idempotencyKey the client-supplied idempotency key
     * @return an {@link Optional} containing the stored record, or empty if not found
     */
    Optional<StoredIdempotencyRecord> findByScopeKeyAndIdempotencyKey(String scopeKey, String idempotencyKey);

    /**
     * Persists a new idempotency record with the given payload hash and serialized response.
     *
     * @param scopeKey       the operation scope
     * @param idempotencyKey the client-supplied idempotency key
     * @param requestHash    SHA-256 hash of the serialized request payload
     * @param responseStatus HTTP status code of the response
     * @param responseBody   serialized JSON response body
     * @return the stored idempotency record
     */
    StoredIdempotencyRecord store(String scopeKey, String idempotencyKey, String requestHash, int responseStatus, String responseBody);
}
