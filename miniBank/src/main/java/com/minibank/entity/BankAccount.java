package com.minibank.entity;

import com.minibank.entity.enums.AccountStatus;
import com.minibank.exception.AccountBlockedException;
import com.minibank.exception.InsufficientFundsException;
import com.minibank.exception.InvalidAmountException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class BankAccount {

    private Long id;
    private final Long userId;
    private final String accountNumber;
    private BigDecimal balance;
    private AccountStatus status;
    private final LocalDateTime createdAt;

    public BankAccount(Long userId, String accountNumber) {
        this(
                userId,
                accountNumber,
                BigDecimal.ZERO,
                AccountStatus.ACTIVE,
                LocalDateTime.now()
        );
    }

    public BankAccount(
            Long userId,
            String accountNumber,
            BigDecimal balance,
            AccountStatus status,
            LocalDateTime createdAt
    ) {
        this.userId = Objects.requireNonNull(userId);
        this.accountNumber = Objects.requireNonNull(accountNumber);
        this.balance = Objects.requireNonNull(balance);
        this.status = Objects.requireNonNull(status);
        this.createdAt = Objects.requireNonNull(createdAt);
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

    public Long getUserId() {
        return userId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void deposit(BigDecimal amount) {
        ensureActive();
        validateAmount(amount);

        balance = balance.add(amount.setScale(2));
    }

    public void withdraw(BigDecimal amount) {
        ensureActive();
        validateAmount(amount);
        validateBalance(amount);

        balance = balance.subtract(amount.setScale(2));
    }

    public void block() {
        if (status != AccountStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only active accounts can be blocked"
            );
        }

        status = AccountStatus.BLOCKED;
    }

    public void unblock() {
        if (status != AccountStatus.BLOCKED) {
            throw new IllegalStateException(
                    "Only blocked accounts can be unblocked"
            );
        }

        status = AccountStatus.ACTIVE;
    }

    public void close() {
        if (status == AccountStatus.CLOSED) {
            throw new IllegalStateException(
                    "Account is already closed"
            );
        }

        if (balance.signum() != 0) {
            throw new IllegalStateException(
                    "Cannot close an account with non-zero balance"
            );
        }

        status = AccountStatus.CLOSED;
    }

    public void ensureActive() {
        if (status == AccountStatus.BLOCKED) {
            throw new AccountBlockedException(
                    "Account is blocked: " + accountNumber
            );
        }

        if (status == AccountStatus.CLOSED) {
            throw new IllegalStateException(
                    "Account is closed: " + accountNumber
            );
        }
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new InvalidAmountException(
                    "Amount must be greater than zero"
            );
        }

        if (amount.stripTrailingZeros().scale() > 2) {
            throw new InvalidAmountException(
                    "Amount cannot contain fractions of a kopeck"
            );
        }
    }

    private void validateBalance(BigDecimal amount) {
        if (balance.compareTo(amount) < 0) {
            throw new InsufficientFundsException(
                    "Insufficient funds on account: " + accountNumber
            );
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        BankAccount account = (BankAccount) o;

        return id != null && id.equals(account.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "BankAccount{" +
                "id=" + id +
                ", userId=" + userId +
                ", accountNumber='" + accountNumber + '\'' +
                ", balance=" + balance +
                ", status=" + status +
                ", createdAt=" + createdAt +
                '}';
    }
}