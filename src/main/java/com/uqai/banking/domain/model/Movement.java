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

/**
 * Immutable JPA entity representing a single debit or credit movement on an account.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
@Entity
@Table(name = "movements")
public class Movement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Enumerated(EnumType.STRING)
    @Column(name = "movement_type", nullable = false, length = 20)
    private MovementType movementType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private MovementDirection direction;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(name = "operation_id", nullable = false, length = 36)
    private String operationId;

    @Column(name = "related_account_id")
    private Long relatedAccountId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    protected Movement() {
    }

    public Movement(Account account, MovementType movementType, MovementDirection direction, BigDecimal amount,
            String description, String operationId, Long relatedAccountId) {
        this.account = account;
        this.movementType = movementType;
        this.direction = direction;
        this.amount = MoneyUtils.normalize(amount);
        this.description = description;
        this.operationId = operationId;
        this.relatedAccountId = relatedAccountId;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now(ZoneOffset.UTC);
        }
        amount = MoneyUtils.normalize(amount);
    }

    public Long getId() {
        return id;
    }

    public Account getAccount() {
        return account;
    }

    public MovementType getMovementType() {
        return movementType;
    }

    public MovementDirection getDirection() {
        return direction;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public String getOperationId() {
        return operationId;
    }

    public Long getRelatedAccountId() {
        return relatedAccountId;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
