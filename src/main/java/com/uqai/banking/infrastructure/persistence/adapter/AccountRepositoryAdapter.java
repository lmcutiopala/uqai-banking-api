package com.uqai.banking.infrastructure.persistence.adapter;

import com.uqai.banking.application.port.out.AccountRepositoryPort;
import com.uqai.banking.domain.model.Account;
import com.uqai.banking.infrastructure.persistence.repository.AccountRepository;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Adapts {@link AccountRepository} to the {@link AccountRepositoryPort} interface.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
@Component
public class AccountRepositoryAdapter implements AccountRepositoryPort {

    private final AccountRepository accountRepository;

    public AccountRepositoryAdapter(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public Optional<Account> findByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber);
    }

    @Override
    public Optional<Account> findByAccountNumberForUpdate(String accountNumber) {
        return accountRepository.findByAccountNumberForUpdate(accountNumber);
    }

    @Override
    public List<Account> findByAccountNumbersForUpdate(Collection<String> accountNumbers) {
        return accountRepository.findAllByAccountNumbersForUpdate(accountNumbers);
    }

    @Override
    public List<Account> findAllByCustomerIdOrderByAccountNumber(Long customerId) {
        return accountRepository.findAllByCustomerIdOrderByAccountNumber(customerId);
    }

    @Override
    public Account save(Account account) {
        return accountRepository.save(account);
    }
}
