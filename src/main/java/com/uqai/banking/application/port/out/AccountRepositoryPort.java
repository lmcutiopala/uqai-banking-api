package com.uqai.banking.application.port.out;

import com.uqai.banking.domain.model.Account;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Outbound port for account persistence operations.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public interface AccountRepositoryPort {

    /**
     * Finds an account by its account number without locking.
     *
     * @param accountNumber the account number to look up
     * @return an {@link Optional} containing the account, or empty if not found
     */
    Optional<Account> findByAccountNumber(String accountNumber);

    /**
     * Finds an account by its account number, acquiring a pessimistic write lock.
     *
     * @param accountNumber the account number to look up
     * @return an {@link Optional} containing the locked account, or empty if not found
     */
    Optional<Account> findByAccountNumberForUpdate(String accountNumber);

    /**
     * Finds multiple accounts by their account numbers, acquiring pessimistic write locks on all.
     *
     * <p>Results are ordered by account number to prevent deadlocks.</p>
     *
     * @param accountNumbers the collection of account numbers to lock
     * @return list of locked accounts found
     */
    List<Account> findByAccountNumbersForUpdate(Collection<String> accountNumbers);

    /**
     * Returns all accounts belonging to a customer, ordered by account number.
     *
     * @param customerId the customer's identifier
     * @return ordered list of accounts for the customer
     */
    List<Account> findAllByCustomerIdOrderByAccountNumber(Long customerId);

    /**
     * Persists or updates an account entity.
     *
     * @param account the account to save
     * @return the saved account
     */
    Account save(Account account);
}
