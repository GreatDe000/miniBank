package com.minibank.service;

import com.minibank.entity.BankAccount;
import com.minibank.entity.Transaction;
import com.minibank.entity.enums.TransactionType;
import com.minibank.exception.AccountBlockedException;
import com.minibank.exception.AccountNotFoundException;
import com.minibank.exception.InsufficientFundsException;
import com.minibank.exception.InvalidAmountException;
import com.minibank.repository.impl.InMemoryAccountRepository;
import com.minibank.repository.impl.InMemoryTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class BankingServiceTest {

    private InMemoryAccountRepository accountRepository;
    private InMemoryTransactionRepository transactionRepository;
    private BankingService bankingService;

    private BankAccount firstAccount;
    private BankAccount secondAccount;

    @BeforeEach
    void setUp() {
        accountRepository = new InMemoryAccountRepository();
        transactionRepository = new InMemoryTransactionRepository();

        bankingService = new BankingService(
                accountRepository,
                transactionRepository
        );

        firstAccount = new BankAccount(1L, "MB-000001");
        secondAccount = new BankAccount(2L, "MB-000002");

        firstAccount.deposit(new BigDecimal("1000.00"));
        secondAccount.deposit(new BigDecimal("200.00"));

        accountRepository.save(firstAccount);
        accountRepository.save(secondAccount);
    }

    @Test
    void shouldDepositMoney() {
        Transaction transaction = bankingService.deposit(
                firstAccount.getId(),
                new BigDecimal("500.00")
        );

        assertEquals(new BigDecimal("1500.00"), firstAccount.getBalance());

        assertNotNull(transaction.getId());
        assertEquals(TransactionType.DEPOSIT, transaction.getType());
        assertNull(transaction.getFromAccountId());
        assertEquals(firstAccount.getId(), transaction.getToAccountId());
        assertEquals(new BigDecimal("500.00"), transaction.getAmount());

        assertEquals(1, transactionRepository.findAll().size());
    }

    @Test
    void shouldWithdrawMoney() {
        Transaction transaction = bankingService.withdraw(
                firstAccount.getId(),
                new BigDecimal("300.00")
        );

        assertEquals(new BigDecimal("700.00"), firstAccount.getBalance());

        assertNotNull(transaction.getId());
        assertEquals(TransactionType.WITHDRAWAL, transaction.getType());
        assertEquals(firstAccount.getId(), transaction.getFromAccountId());
        assertNull(transaction.getToAccountId());
        assertEquals(new BigDecimal("300.00"), transaction.getAmount());

        assertEquals(1, transactionRepository.findAll().size());
    }

    @Test
    void shouldTransferMoney() {
        Transaction transaction = bankingService.transfer(
                firstAccount.getId(),
                secondAccount.getId(),
                new BigDecimal("300.00")
        );

        assertEquals(new BigDecimal("700.00"), firstAccount.getBalance());
        assertEquals(new BigDecimal("500.00"), secondAccount.getBalance());

        assertNotNull(transaction.getId());
        assertEquals(TransactionType.TRANSFER, transaction.getType());
        assertEquals(firstAccount.getId(), transaction.getFromAccountId());
        assertEquals(secondAccount.getId(), transaction.getToAccountId());
        assertEquals(new BigDecimal("300.00"), transaction.getAmount());

        assertEquals(1, transactionRepository.findAll().size());
    }

    @Test
    void shouldTransferMoneyInReverseDirection() {
        bankingService.transfer(
                secondAccount.getId(),
                firstAccount.getId(),
                new BigDecimal("100.00")
        );

        assertEquals(new BigDecimal("1100.00"), firstAccount.getBalance());
        assertEquals(new BigDecimal("100.00"), secondAccount.getBalance());

        assertEquals(1, transactionRepository.findAll().size());
    }

    @Test
    void shouldRejectInvalidAmount() {
        assertThrows(InvalidAmountException.class,
                () -> bankingService.deposit(
                        firstAccount.getId(), BigDecimal.ZERO
                ));

        assertThrows(InvalidAmountException.class,
                () -> bankingService.withdraw(
                        firstAccount.getId(), new BigDecimal("-100.00")
                ));

        assertThrows(InvalidAmountException.class,
                () -> bankingService.transfer(
                        firstAccount.getId(),
                        secondAccount.getId(),
                        new BigDecimal("10.001")
                ));

        assertInitialState();
    }

    @Test
    void shouldRejectWithdrawalWithInsufficientFunds() {
        assertThrows(InsufficientFundsException.class,
                () -> bankingService.withdraw(
                        firstAccount.getId(),
                        new BigDecimal("1500.00")
                ));

        assertInitialState();
    }

    @Test
    void shouldRejectTransferWithInsufficientFunds() {
        assertThrows(InsufficientFundsException.class,
                () -> bankingService.transfer(
                        firstAccount.getId(),
                        secondAccount.getId(),
                        new BigDecimal("1500.00")
                ));

        assertInitialState();
    }

    @Test
    void shouldRejectTransferToSameAccount() {
        assertThrows(IllegalArgumentException.class,
                () -> bankingService.transfer(
                        firstAccount.getId(),
                        firstAccount.getId(),
                        new BigDecimal("100.00")
                ));

        assertInitialState();
    }

    @Test
    void shouldRejectOperationsOnUnknownAccount() {
        BigDecimal amount = new BigDecimal("100.00");

        assertThrows(AccountNotFoundException.class,
                () -> bankingService.deposit(999L, amount));

        assertThrows(AccountNotFoundException.class,
                () -> bankingService.withdraw(999L, amount));

        assertThrows(AccountNotFoundException.class,
                () -> bankingService.transfer(
                        firstAccount.getId(), 999L, amount
                ));

        assertInitialState();
    }

    @Test
    void shouldRejectOperationsOnBlockedAccount() {
        secondAccount.block();

        BigDecimal amount = new BigDecimal("100.00");

        assertThrows(AccountBlockedException.class,
                () -> bankingService.deposit(
                        secondAccount.getId(), amount
                ));

        assertThrows(AccountBlockedException.class,
                () -> bankingService.withdraw(
                        secondAccount.getId(), amount
                ));

        assertThrows(AccountBlockedException.class,
                () -> bankingService.transfer(
                        firstAccount.getId(),
                        secondAccount.getId(),
                        amount
                ));

        assertInitialState();
    }

    @Test
    void shouldRejectOperationsOnClosedAccount() {
        BankAccount closedAccount = new BankAccount(3L, "MB-000003");
        closedAccount.close();

        accountRepository.save(closedAccount);

        BigDecimal amount = new BigDecimal("100.00");

        assertThrows(IllegalStateException.class,
                () -> bankingService.deposit(
                        closedAccount.getId(), amount
                ));

        assertThrows(IllegalStateException.class,
                () -> bankingService.transfer(
                        firstAccount.getId(),
                        closedAccount.getId(),
                        amount
                ));

        assertEquals(BigDecimal.ZERO, closedAccount.getBalance());

        assertInitialState();
    }

    private void assertInitialState() {
        assertEquals(new BigDecimal("1000.00"), firstAccount.getBalance());
        assertEquals(new BigDecimal("200.00"), secondAccount.getBalance());
        assertTrue(transactionRepository.findAll().isEmpty());
    }
}