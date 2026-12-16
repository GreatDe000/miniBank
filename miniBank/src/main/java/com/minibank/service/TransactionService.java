package com.minibank.service;

import com.minibank.entity.Transaction;
import com.minibank.entity.enums.TransactionType;
import com.minibank.exception.AccountNotFoundException;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.TransactionRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    public TransactionService(
            TransactionRepository transactionRepository,
            AccountRepository accountRepository
    ) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
    }

    public List<Transaction> getAllTransactions() {
        return sortByDate(transactionRepository.findAll());
    }

    public List<Transaction> getTransactionsByAccountId(
            Long accountId
    ) {
        checkAccountExists(accountId);

        return sortByDate(
                transactionRepository.findAllByAccountId(accountId)
        );
    }

    public List<Transaction> getTransactionsByType(
            Long accountId,
            TransactionType type
    ) {
        if (type == null) {
            throw new IllegalArgumentException(
                    "Transaction type cannot be null"
            );
        }

        return getTransactionsByAccountId(accountId).stream()
                .filter(transaction -> transaction.getType() == type)
                .toList();
    }

    public List<Transaction> getTransactionsByPeriod(
            Long accountId,
            LocalDate startDate,
            LocalDate endDate
    ) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Dates cannot be null"
            );
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date"
            );
        }

        return getTransactionsByAccountId(accountId).stream()
                .filter(transaction -> {
                    LocalDate date = transaction.getCreatedAt()
                            .toLocalDate();

                    return !date.isBefore(startDate)
                            && !date.isAfter(endDate);
                })
                .toList();
    }

    public BigDecimal getTotalIncome(Long accountId) {
        return getTransactionsByAccountId(accountId).stream()
                .filter(transaction ->
                        accountId.equals(transaction.getToAccountId()))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }

    public BigDecimal getTotalExpenses(Long accountId) {
        return getTransactionsByAccountId(accountId).stream()
                .filter(transaction ->
                        accountId.equals(transaction.getFromAccountId()))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }

    private List<Transaction> sortByDate(
            List<Transaction> transactions
    ) {
        return transactions.stream()
                .sorted(
                        Comparator.comparing(Transaction::getCreatedAt)
                                .thenComparing(Transaction::getId)
                                .reversed()
                )
                .toList();
    }

    private void checkAccountExists(Long accountId) {
        if (accountId == null
                || !accountRepository.existsById(accountId)) {
            throw new AccountNotFoundException(
                    "Account not found with ID: " + accountId
            );
        }
    }
}