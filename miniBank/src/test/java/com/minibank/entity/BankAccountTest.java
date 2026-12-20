package com.minibank.entity;

import com.minibank.entity.enums.AccountStatus;
import com.minibank.exception.AccountBlockedException;
import com.minibank.exception.InsufficientFundsException;
import com.minibank.exception.InvalidAmountException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class BankAccountTest {

    private BankAccount account;

    @BeforeEach
    void setUp() {
        account = new BankAccount(1L, "MB-000001");
    }

    @Test
    void shouldCreateActiveAccountWithZeroBalance() {
        assertEquals(AccountStatus.ACTIVE, account.getStatus());
        assertEquals(BigDecimal.ZERO, account.getBalance());
        assertEquals(1L, account.getUserId());
        assertEquals("MB-000001", account.getAccountNumber());
    }

    @Test
    void shouldDepositMoney() {
        account.deposit(new BigDecimal("500.00"));

        assertEquals(new BigDecimal("500.00"), account.getBalance());
    }

    @Test
    void shouldWithdrawMoney() {
        account.deposit(new BigDecimal("500.00"));
        account.withdraw(new BigDecimal("200.00"));

        assertEquals(new BigDecimal("300.00"), account.getBalance());
    }

    @Test
    void shouldRejectNegativeDeposit() {
        assertThrows(InvalidAmountException.class,
                () -> account.deposit(new BigDecimal("-100.00")));

        assertEquals(BigDecimal.ZERO, account.getBalance());
    }

    @Test
    void shouldRejectZeroDeposit() {
        assertThrows(InvalidAmountException.class,
                () -> account.deposit(BigDecimal.ZERO));
    }

    @Test
    void shouldRejectAmountWithFractionsOfKopeck() {
        assertThrows(InvalidAmountException.class,
                () -> account.deposit(new BigDecimal("10.001")));
    }

    @Test
    void shouldRejectWithdrawalWithInsufficientFunds() {
        account.deposit(new BigDecimal("100.00"));

        assertThrows(InsufficientFundsException.class,
                () -> account.withdraw(new BigDecimal("200.00")));

        assertEquals(new BigDecimal("100.00"), account.getBalance());
    }

    @Test
    void shouldBlockAndUnblockAccount() {
        account.block();

        assertEquals(AccountStatus.BLOCKED, account.getStatus());

        account.unblock();

        assertEquals(AccountStatus.ACTIVE, account.getStatus());
    }

    @Test
    void shouldRejectOperationsOnBlockedAccount() {
        account.deposit(new BigDecimal("100.00"));
        account.block();

        assertThrows(AccountBlockedException.class,
                () -> account.deposit(new BigDecimal("50.00")));

        assertThrows(AccountBlockedException.class,
                () -> account.withdraw(new BigDecimal("50.00")));

        assertEquals(new BigDecimal("100.00"), account.getBalance());
    }

    @Test
    void shouldCloseAccountWithZeroBalance() {
        account.close();

        assertEquals(AccountStatus.CLOSED, account.getStatus());
    }

    @Test
    void shouldRejectClosingAccountWithNonZeroBalance() {
        account.deposit(new BigDecimal("100.00"));

        assertThrows(IllegalStateException.class, account::close);

        assertEquals(AccountStatus.ACTIVE, account.getStatus());
    }
}