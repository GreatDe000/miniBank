package com.minibank.service;

import com.minibank.entity.BankAccount;
import com.minibank.exception.AccountNotFoundException;
import com.minibank.exception.UserNotFoundException;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.TransactionRunner;
import com.minibank.repository.UserRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final TransactionRunner transactions;

    public AccountService(
            AccountRepository accountRepository,
            UserRepository userRepository
    ) {
        this(
                accountRepository,
                userRepository,
                TransactionRunner.direct()
        );
    }

    public AccountService(
            AccountRepository accountRepository,
            UserRepository userRepository,
            TransactionRunner transactions
    ) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
        this.transactions = transactions;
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
        return changeStatus(accountId, BankAccount::block);
    }

    public BankAccount unblockAccount(Long accountId) {
        return changeStatus(accountId, BankAccount::unblock);
    }

    public BankAccount closeAccount(Long accountId) {
        return changeStatus(accountId, BankAccount::close);
    }

    private BankAccount changeStatus(
            Long accountId,
            Consumer<BankAccount> change
    ) {
        return transactions.inTransaction(() -> {

            BankAccount account = accountRepository
                    .findByIdForUpdate(accountId)
                    .orElseThrow(() -> new AccountNotFoundException(
                            "Account not found with ID: " + accountId
                    ));

            change.accept(account);

            return accountRepository.save(account);
        });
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
                    accountRepository.nextAccountNumber()
            );

        } while (accountRepository
                .findByAccountNumber(accountNumber)
                .isPresent());

        return accountNumber;
    }
}