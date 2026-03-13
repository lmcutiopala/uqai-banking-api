package com.uqai.banking.infrastructure.persistence.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.uqai.banking.domain.model.Account;

import jakarta.persistence.LockModeType;

/**
 * Spring Data JPA repository for {@link Account} entities.
 *
 * <p>Provides pessimistic write lock queries to safely load accounts before mutations.</p>
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public interface AccountRepository extends JpaRepository<Account, Long> {

    /**
     * Finds an account by its account number without locking.
     *
     * @param accountNumber the account number to look up
     * @return an {@link Optional} containing the account, or empty if not found
     */
    Optional<Account> findByAccountNumber(String accountNumber);

    /**
     * Finds an account by its account number with a {@code PESSIMISTIC_WRITE} lock,
     * eager-fetching the associated customer.
     *
     * @param accountNumber the account number to lock and load
     * @return an {@link Optional} containing the locked account, or empty if not found
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a join fetch a.customer where a.accountNumber = :accountNumber")
    Optional<Account> findByAccountNumberForUpdate(@Param("accountNumber") String accountNumber);

    /**
     * Finds multiple accounts by their account numbers with {@code PESSIMISTIC_WRITE} locks,
     * ordered by account number to prevent deadlocks.
     *
     * @param accountNumbers the collection of account numbers to lock
     * @return list of locked accounts, ordered by account number
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a join fetch a.customer where a.accountNumber in :accountNumbers order by a.accountNumber")
    List<Account> findAllByAccountNumbersForUpdate(@Param("accountNumbers") Collection<String> accountNumbers);

    /**
     * Returns all accounts for a given customer, ordered by account number.
     *
     * @param customerId the customer's identifier
     * @return ordered list of the customer's accounts
     */
    List<Account> findAllByCustomerIdOrderByAccountNumber(Long customerId);
}
