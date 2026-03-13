package com.uqai.banking.application.port.out;

import com.uqai.banking.domain.model.Movement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Outbound port for movement persistence operations.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public interface MovementRepositoryPort {

    /**
     * Returns a paginated list of movements for the given account number.
     *
     * @param accountNumber the account whose movements are queried
     * @param pageable      pagination and sorting parameters
     * @return a page of movements
     */
    Page<Movement> findByAccountNumber(String accountNumber, Pageable pageable);

    /**
     * Persists a movement entity.
     *
     * @param movement the movement to save
     * @return the saved movement
     */
    Movement save(Movement movement);
}
