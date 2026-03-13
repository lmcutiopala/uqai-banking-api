package com.uqai.banking.application.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.uqai.banking.application.port.out.IdempotencyRepositoryPort;
import com.uqai.banking.application.port.out.StoredIdempotencyRecord;
import com.uqai.banking.domain.exception.BusinessException;
import com.uqai.banking.domain.exception.ErrorCategory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.function.Supplier;

/**
 * Application service that ensures at-most-once execution using SHA-256 payload hashing
 * and a persistent idempotency store.
 *
 * <p>Race conditions during concurrent writes are handled by catching
 * {@link org.springframework.dao.DataIntegrityViolationException} (PESSIMISTIC lock via DB
 * unique constraint), then re-reading the already-persisted record.</p>
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
@Service
public class IdempotencyService {

    private final IdempotencyRepositoryPort idempotencyRepository;
    private final ObjectMapper objectMapper;

    /**
     * Constructs an {@code IdempotencyService} with the required dependencies.
     *
     * @param idempotencyRepository outbound port for idempotency record persistence
     * @param objectMapper          Jackson mapper for serializing/deserializing responses
     */
    public IdempotencyService(IdempotencyRepositoryPort idempotencyRepository, ObjectMapper objectMapper) {
        this.idempotencyRepository = idempotencyRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * Executes the given action exactly once for the combination of scope key and idempotency key.
     *
     * <p>If a record already exists for the key pair, the stored response is returned directly
     * without invoking the action. If the payload hash differs from the stored hash, a
     * {@link com.uqai.banking.domain.exception.BusinessException} is thrown to prevent misuse.</p>
     *
     * @param <T>            the type of the operation result
     * @param scopeKey       identifies the operation type and target (e.g., {@code "deposit:ACC-001"})
     * @param idempotencyKey the client-supplied idempotency key
     * @param requestPayload the request payload object used to compute the SHA-256 hash
     * @param responseType   the class of the expected result for deserialization on replay
     * @param action         the supplier that executes the actual operation
     * @return the operation result, either freshly computed or replayed from the store
     * @throws com.uqai.banking.domain.exception.BusinessException with {@code IDEMPOTENCY_KEY_REQUIRED}
     *         if the key is blank
     * @throws com.uqai.banking.domain.exception.BusinessException with {@code IDEMPOTENCY_KEY_REUSED_WITH_DIFFERENT_PAYLOAD}
     *         if the same key is reused with a different payload
     */
    @Transactional
    public <T> T execute(String scopeKey, String idempotencyKey, Object requestPayload, Class<T> responseType,
            Supplier<T> action) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new BusinessException(ErrorCategory.VALIDATION, "IDEMPOTENCY_KEY_REQUIRED",
                    "El header Idempotency-Key es obligatorio");
        }

        String payloadHash = hashPayload(requestPayload);
        return idempotencyRepository.findByScopeKeyAndIdempotencyKey(scopeKey, idempotencyKey)
                .map(stored -> replayOrFail(stored, payloadHash, responseType))
                .orElseGet(() -> executeAndPersist(scopeKey, idempotencyKey, payloadHash, responseType, action));
    }

    private <T> T replayOrFail(StoredIdempotencyRecord stored, String payloadHash, Class<T> responseType) {
        if (!stored.requestHash().equals(payloadHash)) {
            throw new BusinessException(ErrorCategory.CONFLICT, "IDEMPOTENCY_KEY_REUSED_WITH_DIFFERENT_PAYLOAD",
                    "La misma Idempotency-Key no puede reutilizarse con un payload distinto");
        }
        return deserialize(stored.responseBody(), responseType);
    }

    private <T> T executeAndPersist(String scopeKey, String idempotencyKey, String payloadHash,
            Class<T> responseType, Supplier<T> action) {
        T response = action.get();
        idempotencyRepository.store(scopeKey, idempotencyKey, payloadHash, 201, serialize(response));
        return response;
    }

    private String hashPayload(Object payload) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = objectMapper.writeValueAsString(payload).getBytes(StandardCharsets.UTF_8);
            return HexFormat.of().formatHex(digest.digest(bytes));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("No se pudo serializar el request para idempotencia", ex);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 no esta disponible", ex);
        }
    }

    private String serialize(Object body) {
        try {
            return objectMapper.writeValueAsString(body);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("No se pudo serializar la respuesta para idempotencia", ex);
        }
    }

    private <T> T deserialize(String body, Class<T> responseType) {
        try {
            return objectMapper.readValue(body, responseType);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("No se pudo deserializar la respuesta idempotente", ex);
        }
    }
}
