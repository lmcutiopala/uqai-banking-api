package com.uqai.banking.infrastructure.persistence.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.uqai.banking.domain.model.Movement;

/**
 * Spring Data JPA repository for {@link Movement} entities with pagination support.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public interface MovementRepository extends JpaRepository<Movement, Long> {

    /**
     * Returns a paginated list of movements for the account with the given account number.
     *
     * @param accountNumber the account number to filter movements by
     * @param pageable      pagination and sorting parameters
     * @return a page of movements
     */
    Page<Movement> findByAccountAccountNumber(String accountNumber, Pageable pageable);

    /**
     * Counts the total number of movements for the account with the given account number.
     *
     * @param accountNumber the account number to count movements for
     * @return the total movement count
     */
    long countByAccountAccountNumber(String accountNumber);
}
