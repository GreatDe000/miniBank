package com.minibank.service;

import com.minibank.entity.BankAccount;
import com.minibank.entity.Transaction;
import com.minibank.entity.enums.TransactionType;
import com.minibank.exception.AccountNotFoundException;
import com.minibank.exception.InvalidAmountException;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.TransactionRepository;

import java.math.BigDecimal;

public class BankingService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public BankingService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository
    ) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    public Transaction deposit(
            Long accountId,
            BigDecimal amount
    ) {
        amount = validateAmount(amount);

        BankAccount account = getAccount(accountId);

        Transaction transaction = new Transaction(
                null,
                account.getId(),
                amount,
                TransactionType.DEPOSIT
        );

        account.deposit(amount);

        accountRepository.save(account);

        return transactionRepository.save(transaction);
    }

    public Transaction withdraw(
            Long accountId,
            BigDecimal amount
    ) {
        amount = validateAmount(amount);

        BankAccount account = getAccount(accountId);

        Transaction transaction = new Transaction(
                account.getId(),
                null,
                amount,
                TransactionType.WITHDRAWAL
        );

        account.withdraw(amount);

        accountRepository.save(account);

        return transactionRepository.save(transaction);
    }

    public Transaction transfer(
            Long fromAccountId,
            Long toAccountId,
            BigDecimal amount
    ) {
        amount = validateAmount(amount);

        BankAccount fromAccount = getAccount(fromAccountId);
        BankAccount toAccount = getAccount(toAccountId);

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

    private BankAccount getAccount(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(
                        "Account not found with ID: " + accountId
                ));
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