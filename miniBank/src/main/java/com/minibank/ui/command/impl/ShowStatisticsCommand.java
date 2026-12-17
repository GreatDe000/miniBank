package com.minibank.ui.command.impl;

import com.minibank.entity.BankAccount;
import com.minibank.service.AccountService;
import com.minibank.service.TransactionService;
import com.minibank.ui.ConsoleHelper;
import com.minibank.ui.Printer;
import com.minibank.ui.command.Command;

import java.math.BigDecimal;

public class ShowStatisticsCommand implements Command {

    private final AccountService accountService;
    private final TransactionService transactionService;
    private final ConsoleHelper console;
    private final Printer printer;

    public ShowStatisticsCommand(
            AccountService accountService,
            TransactionService transactionService,
            ConsoleHelper console,
            Printer printer
    ) {
        this.accountService = accountService;
        this.transactionService = transactionService;
        this.console = console;
        this.printer = printer;
    }

    @Override
    public void execute() {
        printer.printTitle("ACCOUNT STATISTICS");

        Long accountId = console.readLong("Enter account ID: ");

        BankAccount account =
                accountService.getAccountById(accountId);

        BigDecimal income =
                transactionService.getTotalIncome(accountId);

        BigDecimal expenses =
                transactionService.getTotalExpenses(accountId);

        int transactionCount = transactionService
                .getTransactionsByAccountId(accountId)
                .size();

        printer.print("Account number: " +
                account.getAccountNumber());

        printer.print("Status: " + account.getStatus());

        printer.print("Current balance: " +
                account.getBalance().toPlainString() + " RUB");

        printer.print("Total income: " +
                income.toPlainString() + " RUB");

        printer.print("Total expenses: " +
                expenses.toPlainString() + " RUB");

        printer.print("Total transactions: " + transactionCount);

        printer.printSeparator();
    }
}