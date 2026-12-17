package com.minibank.repository.impl;

import com.minibank.entity.Transaction;
import com.minibank.repository.TransactionRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class InMemoryTransactionRepository
        implements TransactionRepository {

    private final List<Transaction> transactions = new ArrayList<>();

    private long nextId = 1;

    @Override
    public Transaction save(Transaction transaction) {
        if (transaction.getId() == null) {
            transaction.assignId(nextId++);
            transactions.add(transaction);
        } else {
            Transaction existing = findById(transaction.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Unknown transaction ID"));

            if (existing != transaction) {
                throw new IllegalArgumentException(
                        "Transaction cannot be replaced");
            }
        }

        return transaction;
    }

    @Override
    public Optional<Transaction> findById(Long id) {
        return transactions.stream()
                .filter(transaction -> Objects.equals(
                        transaction.getId(), id))
                .findFirst();
    }

    @Override
    public List<Transaction> findAllByAccountId(Long accountId) {
        Objects.requireNonNull(accountId, "Account ID is required");

        return transactions.stream()
                .filter(transaction ->
                        accountId.equals(transaction.getFromAccountId())
                                || accountId.equals(
                                transaction.getToAccountId()))
                .toList();
    }

    @Override
    public List<Transaction> findAll() {
        return new ArrayList<>(transactions);
    }
}