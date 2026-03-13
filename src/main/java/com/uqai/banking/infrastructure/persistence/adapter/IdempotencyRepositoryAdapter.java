package com.uqai.banking.infrastructure.persistence.adapter;

import com.uqai.banking.application.port.out.IdempotencyRepositoryPort;
import com.uqai.banking.application.port.out.StoredIdempotencyRecord;
import com.uqai.banking.domain.model.IdempotencyRecord;
import com.uqai.banking.infrastructure.persistence.repository.IdempotencyRecordRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Adapts {@link IdempotencyRecordRepository} to the {@link IdempotencyRepositoryPort} interface.
 *
 * <p>Handles {@link DataIntegrityViolationException} for concurrent idempotency writes by
 * re-reading the record that was inserted by a competing thread.</p>
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
@Component
public class IdempotencyRepositoryAdapter implements IdempotencyRepositoryPort {

    private final IdempotencyRecordRepository idempotencyRecordRepository;

    public IdempotencyRepositoryAdapter(IdempotencyRecordRepository idempotencyRecordRepository) {
        this.idempotencyRecordRepository = idempotencyRecordRepository;
    }

    @Override
    public Optional<StoredIdempotencyRecord> findByScopeKeyAndIdempotencyKey(String scopeKey, String idempotencyKey) {
        return idempotencyRecordRepository.findByScopeKeyAndIdempotencyKey(scopeKey, idempotencyKey)
                .map(r -> new StoredIdempotencyRecord(r.getRequestHash(), r.getResponseStatus(), r.getResponseBody()));
    }

    @Override
    public StoredIdempotencyRecord store(String scopeKey, String idempotencyKey, String requestHash, int responseStatus, String responseBody) {
        IdempotencyRecord record = new IdempotencyRecord(scopeKey, idempotencyKey, requestHash, responseStatus, responseBody);
        try {
            IdempotencyRecord saved = idempotencyRecordRepository.saveAndFlush(record);
            return new StoredIdempotencyRecord(saved.getRequestHash(), saved.getResponseStatus(), saved.getResponseBody());
        } catch (DataIntegrityViolationException ex) {
            return idempotencyRecordRepository.findByScopeKeyAndIdempotencyKey(scopeKey, idempotencyKey)
                    .map(r -> new StoredIdempotencyRecord(r.getRequestHash(), r.getResponseStatus(), r.getResponseBody()))
                    .orElseThrow(() -> ex);
        }
    }
}
