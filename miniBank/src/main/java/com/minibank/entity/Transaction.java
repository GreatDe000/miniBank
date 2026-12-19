package com.minibank.entity;

import com.minibank.entity.enums.TransactionType;
import com.minibank.exception.InvalidAmountException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.time.temporal.ChronoUnit;

public class Transaction {

    private Long id;
    private final Long fromAccountId;
    private final Long toAccountId;
    private final BigDecimal amount;
    private final TransactionType type;
    private final LocalDateTime createdAt;

    public Transaction(
            Long fromAccountId,
            Long toAccountId,
            BigDecimal amount,
            TransactionType type
    ) {
        this(
                fromAccountId,
                toAccountId,
                amount,
                type,
                LocalDateTime.now()
        );
    }

    public Transaction(
            Long fromAccountId,
            Long toAccountId,
            BigDecimal amount,
            TransactionType type,
            LocalDateTime createdAt
    ) {
        this.type = Objects.requireNonNull(type);

        if (amount == null || amount.signum() <= 0) {
            throw new InvalidAmountException(
                    "Amount must be greater than zero"
            );
        }

        validateAccounts(fromAccountId, toAccountId, type);

        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.amount = amount;
        this.createdAt = Objects.requireNonNull(createdAt)
                .truncatedTo(ChronoUnit.MICROS);
    }

    private void validateAccounts(
            Long fromAccountId,
            Long toAccountId,
            TransactionType type
    ) {
        boolean valid = switch (type) {
            case DEPOSIT ->
                    fromAccountId == null && toAccountId != null;

            case WITHDRAWAL ->
                    fromAccountId != null && toAccountId == null;

            case TRANSFER ->
                    fromAccountId != null
                            && toAccountId != null
                            && !fromAccountId.equals(toAccountId);
        };

        if (!valid) {
            throw new IllegalArgumentException(
                    "Invalid accounts for transaction type: " + type
            );
        }
    }

    public Long getId() {
        return id;
    }

    public void assignId(Long id) {
        if (this.id != null) {
            throw new IllegalStateException("ID is already assigned");
        }

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid ID");
        }

        this.id = id;
    }

    public Long getFromAccountId() {
        return fromAccountId;
    }

    public Long getToAccountId() {
        return toAccountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public TransactionType getType() {
        return type;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Transaction transaction = (Transaction) o;

        return id != null && id.equals(transaction.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + id +
                ", fromAccountId=" + fromAccountId +
                ", toAccountId=" + toAccountId +
                ", amount=" + amount +
                ", type=" + type +
                ", createdAt=" + createdAt +
                '}';
    }
}