package com.uqai.banking.infrastructure.persistence.adapter;

import com.uqai.banking.application.port.out.MovementRepositoryPort;
import com.uqai.banking.domain.model.Movement;
import com.uqai.banking.infrastructure.persistence.repository.MovementRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

/**
 * Adapts {@link MovementRepository} to the {@link MovementRepositoryPort} interface.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
@Component
public class MovementRepositoryAdapter implements MovementRepositoryPort {

    private final MovementRepository movementRepository;

    public MovementRepositoryAdapter(MovementRepository movementRepository) {
        this.movementRepository = movementRepository;
    }

    @Override
    public Page<Movement> findByAccountNumber(String accountNumber, Pageable pageable) {
        return movementRepository.findByAccountAccountNumber(accountNumber, pageable);
    }

    @Override
    public Movement save(Movement movement) {
        return movementRepository.save(movement);
    }
}
