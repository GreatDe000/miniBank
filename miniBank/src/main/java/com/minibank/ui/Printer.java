package com.minibank.ui;

import com.minibank.entity.User;
import com.minibank.entity.BankAccount;
import com.minibank.entity.Transaction;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class Printer {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    public void print(String message) {
        System.out.println(message);
    }

    public void printPrompt(String message) {
        System.out.print(message);
    }

    public void printError(String message) {
        System.out.println("[ERROR] " + message);
    }

    public void printSuccess(String message) {
        System.out.println("[SUCCESS] " + message);
    }

    public void printSeparator() {
        System.out.println("========================================");
    }

    public void printTitle(String title) {
        printSeparator();
        print(title);
        printSeparator();
    }

    public void printUser(User user) {
        print("ID: " + user.getId());
        print("Full name: " + user.getFullName());
        print("Phone number: " + user.getPhoneNumber());
        print("Created at: " +
                user.getCreatedAt().format(DATE_FORMATTER));
        printSeparator();
    }

    public void printUsers(List<User> users) {
        if (users.isEmpty()) {
            print("No users found.");
            return;
        }

        for (User user : users) {
            printUser(user);
        }
    }

    public void printAccount(BankAccount account) {
        print("ID: " + account.getId());
        print("Account number: " + account.getAccountNumber());
        print("Owner ID: " + account.getUserId());
        print("Balance: " +
                account.getBalance().toPlainString() + " RUB");
        print("Status: " + account.getStatus());
        print("Created at: " +
                account.getCreatedAt().format(DATE_FORMATTER));
        printSeparator();
    }

    public void printAccounts(List<BankAccount> accounts) {
        if (accounts.isEmpty()) {
            print("No accounts found.");
            return;
        }

        for (BankAccount account : accounts) {
            printAccount(account);
        }
    }

    public void printTransaction(Transaction transaction) {
        print("Transaction ID: " + transaction.getId());
        print("Type: " + transaction.getType());

        print("From account: " +
                formatAccountId(transaction.getFromAccountId()));

        print("To account: " +
                formatAccountId(transaction.getToAccountId()));

        print("Amount: " +
                transaction.getAmount().toPlainString() + " RUB");

        print("Date: " +
                transaction.getCreatedAt().format(DATE_FORMATTER));

        printSeparator();
    }

    public void printTransactions(List<Transaction> transactions) {
        if (transactions.isEmpty()) {
            print("No transactions found.");
            return;
        }

        for (Transaction transaction : transactions) {
            printTransaction(transaction);
        }
    }

    private String formatAccountId(Long accountId) {
        return accountId == null
                ? "External"
                : accountId.toString();
    }
}