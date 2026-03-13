package com.uqai.banking.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import com.uqai.banking.domain.util.MoneyUtils;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/**
 * JPA entity representing a bank account with domain logic for deposits and withdrawals.
 *
 * <p>Uses optimistic locking ({@code @Version}) to detect concurrent modifications,
 * and stores monetary values with DECIMAL(19,4) precision via {@link com.uqai.banking.domain.util.MoneyUtils}.</p>
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "account_number", nullable = false, unique = true, length = 30)
    private String accountNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 20)
    private AccountType accountType;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal balance;

    @Column(nullable = false, length = 3)
    private String currency;

    @Version
    @Column(nullable = false)
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    protected Account() {
    }

    public Account(Customer customer, String accountNumber, AccountType accountType, BigDecimal balance, String currency) {
        this.customer = customer;
        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.balance = MoneyUtils.normalize(balance);
        this.currency = currency;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now(ZoneOffset.UTC);
        }
        if (balance == null) {
            balance = MoneyUtils.zero();
        }
        balance = MoneyUtils.normalize(balance);
    }

    /**
     * Adds the given amount to the account balance.
     *
     * @param amount the amount to deposit; must be positive
     * @throws com.uqai.banking.domain.exception.BusinessException with {@code INVALID_AMOUNT} if amount is not positive
     */
    public void deposit(BigDecimal amount) {
        balance = MoneyUtils.normalize(balance.add(MoneyUtils.requirePositive(amount)));
    }

    /**
     * Subtracts the given amount from the account balance.
     *
     * @param amount the amount to withdraw; must be positive and not exceed the current balance
     * @throws com.uqai.banking.domain.exception.BusinessException with {@code INVALID_AMOUNT} if amount is not positive
     * @throws com.uqai.banking.domain.exception.BusinessException with {@code INSUFFICIENT_FUNDS} if balance is insufficient
     */
    public void withdraw(BigDecimal amount) {
        BigDecimal normalizedAmount = MoneyUtils.requirePositive(amount);
        if (balance.compareTo(normalizedAmount) < 0) {
            throw MoneyUtils.insufficientFunds(accountNumber);
        }
        balance = MoneyUtils.normalize(balance.subtract(normalizedAmount));
    }

    public Long getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public String getCurrency() {
        return currency;
    }

    public Long getVersion() {
        return version;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
