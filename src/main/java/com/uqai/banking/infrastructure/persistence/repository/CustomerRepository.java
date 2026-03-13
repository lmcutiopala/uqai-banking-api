package com.uqai.banking.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uqai.banking.domain.model.Customer;

/**
 * Spring Data JPA repository for {@link Customer} entities.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
