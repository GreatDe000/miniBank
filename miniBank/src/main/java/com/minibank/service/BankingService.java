package com.minibank.service;

import com.minibank.entity.BankAccount;
import com.minibank.entity.Transaction;
import com.minibank.entity.enums.TransactionType;
import com.minibank.exception.AccountNotFoundException;
import com.minibank.exception.InvalidAmountException;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.TransactionRepository;
import com.minibank.repository.TransactionRunner;

import java.math.BigDecimal;
import java.util.Optional;

public class BankingService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionRunner transactions;

    public BankingService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository
    ) {
        this(
                accountRepository,
                transactionRepository,
                TransactionRunner.direct()
        );
    }

    public BankingService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            TransactionRunner transactions
    ) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.transactions = transactions;
    }

    public Transaction deposit(Long accountId, BigDecimal amount) {

        BigDecimal validAmount = validateAmount(amount);

        return transactions.inTransaction(() -> {

            BankAccount account = lockAccount(accountId);

            account.deposit(validAmount);
            accountRepository.save(account);

            Transaction transaction = new Transaction(
                    null,
                    account.getId(),
                    validAmount,
                    TransactionType.DEPOSIT
            );

            return transactionRepository.save(transaction);
        });
    }

    public Transaction withdraw(Long accountId, BigDecimal amount) {

        BigDecimal validAmount = validateAmount(amount);

        return transactions.inTransaction(() -> {

            BankAccount account = lockAccount(accountId);

            account.withdraw(validAmount);
            accountRepository.save(account);

            Transaction transaction = new Transaction(
                    account.getId(),
                    null,
                    validAmount,
                    TransactionType.WITHDRAWAL
            );

            return transactionRepository.save(transaction);
        });
    }

    public Transaction transfer(
            Long fromAccountId,
            Long toAccountId,
            BigDecimal amount
    ) {
        BigDecimal validAmount = validateAmount(amount);

        return transactions.inTransaction(() ->
                transferLocked(fromAccountId, toAccountId, validAmount)
        );
    }

    private Transaction transferLocked(
            Long fromAccountId,
            Long toAccountId,
            BigDecimal amount
    ) {
        Optional<BankAccount> from;
        Optional<BankAccount> to;

        if (fromAccountId != null
                && toAccountId != null
                && fromAccountId > toAccountId) {

            to = accountRepository.findByIdForUpdate(toAccountId);
            from = accountRepository.findByIdForUpdate(fromAccountId);

        } else {

            from = accountRepository.findByIdForUpdate(fromAccountId);
            to = accountRepository.findByIdForUpdate(toAccountId);
        }

        BankAccount fromAccount = requireAccount(from, fromAccountId);
        BankAccount toAccount = requireAccount(to, toAccountId);

        if (fromAccount.getId().equals(toAccount.getId())) {
            throw new IllegalArgumentException(
                    "Cannot transfer money to the same account"
            );
        }

        fromAccount.ensureActive();
        toAccount.ensureActive();

        Transaction transaction = new Transaction(
                fromAccount.getId(),
                toAccount.getId(),
                amount,
                TransactionType.TRANSFER
        );

        fromAccount.withdraw(amount);
        toAccount.deposit(amount);

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        return transactionRepository.save(transaction);
    }

    private BankAccount lockAccount(Long accountId) {
        return requireAccount(
                accountRepository.findByIdForUpdate(accountId),
                accountId
        );
    }

    private BankAccount requireAccount(
            Optional<BankAccount> account,
            Long accountId
    ) {
        return account.orElseThrow(() ->
                new AccountNotFoundException(
                        "Account not found with ID: " + accountId
                )
        );
    }

    private BigDecimal validateAmount(BigDecimal amount) {

        if (amount == null || amount.signum() <= 0) {
            throw new InvalidAmountException(
                    "Amount must be greater than zero"
            );
        }

        if (amount.stripTrailingZeros().scale() > 2) {
            throw new InvalidAmountException(
                    "Amount cannot contain fractions of a kopeck"
            );
        }

        return amount.setScale(2);
    }
}