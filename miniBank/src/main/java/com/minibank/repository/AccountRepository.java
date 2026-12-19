package com.minibank.repository;

import com.minibank.entity.BankAccount;

import java.util.List;
import java.util.Optional;

public interface AccountRepository {

    long nextAccountNumber();

    BankAccount save(BankAccount account);

    Optional<BankAccount> findById(Long id);

    default Optional<BankAccount> findByIdForUpdate(Long id) {
        return findById(id);
    }

    Optional<BankAccount> findByAccountNumber(String accountNumber);

    List<BankAccount> findAllByUserId(Long userId);

    List<BankAccount> findAll();

    boolean existsById(Long id);
}