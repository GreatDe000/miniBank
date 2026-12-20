package com.minibank.service;

import com.minibank.entity.BankAccount;
import com.minibank.entity.Transaction;
import com.minibank.entity.enums.TransactionType;
import com.minibank.exception.AccountNotFoundException;
import com.minibank.repository.impl.InMemoryAccountRepository;
import com.minibank.repository.impl.InMemoryTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TransactionServiceTest {

    private InMemoryTransactionRepository transactionRepository;
    private TransactionService transactionService;

    private BankAccount firstAccount;
    private BankAccount secondAccount;
    private BankAccount emptyAccount;

    private Transaction deposit;
    private Transaction withdrawal;
    private Transaction outgoingTransfer;
    private Transaction incomingTransfer;
    private Transaction anotherDeposit;

    @BeforeEach
    void setUp() {
        InMemoryAccountRepository accountRepository =
                new InMemoryAccountRepository();

        transactionRepository = new InMemoryTransactionRepository();

        transactionService = new TransactionService(
                transactionRepository,
                accountRepository
        );

        firstAccount = accountRepository.save(
                new BankAccount(1L, "MB-000001")
        );

        secondAccount = accountRepository.save(
                new BankAccount(2L, "MB-000002")
        );

        emptyAccount = accountRepository.save(
                new BankAccount(3L, "MB-000003")
        );

        deposit = saveTransaction(
                null, firstAccount.getId(),
                "1000.00", TransactionType.DEPOSIT, 10
        );

        incomingTransfer = saveTransaction(
                secondAccount.getId(), firstAccount.getId(),
                "100.00", TransactionType.TRANSFER, 13
        );

        withdrawal = saveTransaction(
                firstAccount.getId(), null,
                "200.00", TransactionType.WITHDRAWAL, 11
        );

        outgoingTransfer = saveTransaction(
                firstAccount.getId(), secondAccount.getId(),
                "300.00", TransactionType.TRANSFER, 12
        );

        anotherDeposit = saveTransaction(
                null, secondAccount.getId(),
                "500.00", TransactionType.DEPOSIT, 14
        );
    }

    @Test
    void shouldReturnAllTransactionsSortedByDate() {
        List<Transaction> transactions =
                transactionService.getAllTransactions();

        assertEquals(
                List.of(
                        anotherDeposit,
                        incomingTransfer,
                        outgoingTransfer,
                        withdrawal,
                        deposit
                ),
                transactions
        );
    }

    @Test
    void shouldReturnTransactionsOfSpecifiedAccount() {
        List<Transaction> transactions =
                transactionService.getTransactionsByAccountId(
                        firstAccount.getId()
                );

        assertEquals(
                List.of(
                        incomingTransfer,
                        outgoingTransfer,
                        withdrawal,
                        deposit
                ),
                transactions
        );
    }

    @Test
    void shouldFilterTransactionsByType() {
        List<Transaction> transactions =
                transactionService.getTransactionsByType(
                        firstAccount.getId(),
                        TransactionType.TRANSFER
                );

        assertEquals(
                List.of(incomingTransfer, outgoingTransfer),
                transactions
        );
    }

    @Test
    void shouldFilterTransactionsByPeriod() {
        List<Transaction> transactions =
                transactionService.getTransactionsByPeriod(
                        firstAccount.getId(),
                        LocalDate.of(2026, 1, 11),
                        LocalDate.of(2026, 1, 12)
                );

        assertEquals(
                List.of(outgoingTransfer, withdrawal),
                transactions
        );
    }

    @Test
    void shouldSortTransactionsWithSameDateById() {
        Transaction latestDeposit = saveTransaction(
                null,
                firstAccount.getId(),
                "50.00",
                TransactionType.DEPOSIT,
                10
        );

        List<Transaction> transactions =
                transactionService.getTransactionsByType(
                        firstAccount.getId(),
                        TransactionType.DEPOSIT
                );

        assertEquals(
                List.of(latestDeposit, deposit),
                transactions
        );
    }

    @Test
    void shouldCalculateTotalIncome() {
        BigDecimal income = transactionService.getTotalIncome(
                firstAccount.getId()
        );

        assertEquals(new BigDecimal("1100.00"), income);
    }

    @Test
    void shouldCalculateTotalExpenses() {
        BigDecimal expenses = transactionService.getTotalExpenses(
                firstAccount.getId()
        );

        assertEquals(new BigDecimal("500.00"), expenses);
    }

    @Test
    void shouldReturnEmptyHistoryForAccountWithoutTransactions() {
        Long accountId = emptyAccount.getId();

        assertTrue(
                transactionService.getTransactionsByAccountId(accountId)
                        .isEmpty()
        );

        assertEquals(
                new BigDecimal("0.00"),
                transactionService.getTotalIncome(accountId)
        );

        assertEquals(
                new BigDecimal("0.00"),
                transactionService.getTotalExpenses(accountId)
        );
    }

    @Test
    void shouldRejectNullTransactionType() {
        assertThrows(IllegalArgumentException.class,
                () -> transactionService.getTransactionsByType(
                        firstAccount.getId(), null
                ));
    }

    @Test
    void shouldRejectInvalidPeriod() {
        assertThrows(IllegalArgumentException.class,
                () -> transactionService.getTransactionsByPeriod(
                        firstAccount.getId(),
                        LocalDate.of(2026, 1, 20),
                        LocalDate.of(2026, 1, 10)
                ));

        assertThrows(IllegalArgumentException.class,
                () -> transactionService.getTransactionsByPeriod(
                        firstAccount.getId(),
                        null,
                        LocalDate.of(2026, 1, 10)
                ));
    }

    @Test
    void shouldThrowExceptionWhenAccountNotFound() {
        assertThrows(AccountNotFoundException.class,
                () -> transactionService.getTransactionsByAccountId(999L));

        assertThrows(AccountNotFoundException.class,
                () -> transactionService.getTotalIncome(999L));

        assertThrows(AccountNotFoundException.class,
                () -> transactionService.getTotalExpenses(999L));
    }

    private Transaction saveTransaction(
            Long fromAccountId,
            Long toAccountId,
            String amount,
            TransactionType type,
            int day
    ) {
        Transaction transaction = new Transaction(
                fromAccountId,
                toAccountId,
                new BigDecimal(amount),
                type,
                LocalDateTime.of(2026, 1, day, 10, 0)
        );

        return transactionRepository.save(transaction);
    }
}