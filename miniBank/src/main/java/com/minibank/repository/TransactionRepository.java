package com.minibank.repository;

import com.minibank.entity.Transaction;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository {

    Transaction save(Transaction transaction);

    Optional<Transaction> findById(Long id);

    List<Transaction> findAllByAccountId(Long accountId);

    List<Transaction> findAll();
}