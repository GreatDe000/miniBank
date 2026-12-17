package com.minibank.service;

import com.minibank.entity.BankAccount;
import com.minibank.exception.AccountNotFoundException;
import com.minibank.exception.UserNotFoundException;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.UserRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    private long nextAccountNumber = 1;

    public AccountService(
            AccountRepository accountRepository,
            UserRepository userRepository
    ) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    public BankAccount openAccount(Long userId) {
        checkUserExists(userId);

        String accountNumber = generateAccountNumber();

        BankAccount account = new BankAccount(
                userId,
                accountNumber
        );

        return accountRepository.save(account);
    }

    public BankAccount getAccountById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(
                        "Account not found with ID: " + id
                ));
    }

    public BankAccount getAccountByNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(
                        "Account not found with number: " + accountNumber
                ));
    }

    public List<BankAccount> getAllAccounts() {
        return accountRepository.findAll();
    }

    public List<BankAccount> getAccountsByUserId(Long userId) {
        checkUserExists(userId);

        return accountRepository.findAllByUserId(userId);
    }

    public BigDecimal getBalance(Long accountId) {
        BankAccount account = getAccountById(accountId);

        return account.getBalance();
    }

    public BankAccount blockAccount(Long accountId) {
        BankAccount account = getAccountById(accountId);

        account.block();

        return accountRepository.save(account);
    }

    public BankAccount unblockAccount(Long accountId) {
        BankAccount account = getAccountById(accountId);

        account.unblock();

        return accountRepository.save(account);
    }

    public BankAccount closeAccount(Long accountId) {
        BankAccount account = getAccountById(accountId);

        account.close();

        return accountRepository.save(account);
    }

    private void checkUserExists(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException(
                    "User not found with ID: " + userId
            );
        }
    }

    private String generateAccountNumber() {
        String accountNumber;

        do {
            accountNumber = String.format(
                    Locale.ROOT,
                    "MB-%06d",
                    nextAccountNumber++
            );
        } while (accountRepository
                .findByAccountNumber(accountNumber)
                .isPresent());

        return accountNumber;
    }
}