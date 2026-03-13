package com.uqai.banking.infrastructure.persistence.adapter;

import com.uqai.banking.application.port.out.CustomerRepositoryPort;
import com.uqai.banking.domain.model.Customer;
import com.uqai.banking.infrastructure.persistence.repository.CustomerRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Adapts {@link CustomerRepository} to the {@link CustomerRepositoryPort} interface.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
@Component
public class CustomerRepositoryAdapter implements CustomerRepositoryPort {

    private final CustomerRepository customerRepository;

    public CustomerRepositoryAdapter(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public Optional<Customer> findById(Long id) {
        return customerRepository.findById(id);
    }
}
