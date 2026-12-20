package com.minibank.repository.impl;

import com.minibank.entity.BankAccount;
import com.minibank.repository.AccountRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class InMemoryAccountRepository implements AccountRepository {

    private final Map<Long, BankAccount> accounts = new HashMap<>();

    private long nextId = 1;

    @Override
    public BankAccount save(BankAccount account) {
        if (account.getId() == null) {
            account.assignId(nextId++);
        } else if (!accounts.containsKey(account.getId())) {
            throw new IllegalArgumentException("Unknown account ID");
        }

        accounts.put(account.getId(), account);

        return account;
    }

    @Override
    public Optional<BankAccount> findById(Long id) {
        return Optional.ofNullable(accounts.get(id));
    }

    @Override
    public Optional<BankAccount> findByAccountNumber(
            String accountNumber
    ) {
        return accounts.values().stream()
                .filter(account -> Objects.equals(
                        account.getAccountNumber(), accountNumber))
                .findFirst();
    }

    @Override
    public List<BankAccount> findAllByUserId(Long userId) {
        return accounts.values().stream()
                .filter(account -> Objects.equals(
                        account.getUserId(), userId))
                .toList();
    }

    @Override
    public List<BankAccount> findAll() {
        return new ArrayList<>(accounts.values());
    }

    @Override
    public boolean existsById(Long id) {
        return accounts.containsKey(id);
    }

    private long nextAccountNumber = 1;

    @Override
    public long nextAccountNumber() {
        return nextAccountNumber++;
    }
}