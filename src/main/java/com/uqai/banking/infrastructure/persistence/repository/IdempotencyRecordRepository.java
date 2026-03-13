package com.uqai.banking.infrastructure.persistence.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uqai.banking.domain.model.IdempotencyRecord;

/**
 * Spring Data JPA repository for {@link IdempotencyRecord} entities.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public interface IdempotencyRecordRepository extends JpaRepository<IdempotencyRecord, Long> {

    /**
     * Finds an idempotency record by its composite lookup key.
     *
     * @param scopeKey       the operation scope key
     * @param idempotencyKey the client-supplied idempotency key
     * @return an {@link Optional} containing the stored record, or empty if not found
     */
    Optional<IdempotencyRecord> findByScopeKeyAndIdempotencyKey(String scopeKey, String idempotencyKey);
}
