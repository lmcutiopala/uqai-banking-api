package com.uqai.banking.application.port.out;

import com.uqai.banking.domain.model.Customer;

import java.util.Optional;

/**
 * Outbound port for customer persistence operations.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public interface CustomerRepositoryPort {

    /**
     * Finds a customer by their unique identifier.
     *
     * @param id the customer's identifier
     * @return an {@link Optional} containing the customer, or empty if not found
     */
    Optional<Customer> findById(Long id);
}
