package com.minibank.ui.command.impl;

import com.minibank.entity.BankAccount;
import com.minibank.service.AccountService;
import com.minibank.ui.ConsoleHelper;
import com.minibank.ui.Printer;
import com.minibank.ui.command.Command;

public class UnblockAccountCommand implements Command {

    private final AccountService accountService;
    private final ConsoleHelper console;
    private final Printer printer;

    public UnblockAccountCommand(
            AccountService accountService,
            ConsoleHelper console,
            Printer printer
    ) {
        this.accountService = accountService;
        this.console = console;
        this.printer = printer;
    }

    @Override
    public void execute() {
        printer.printTitle("UNBLOCK ACCOUNT");

        Long accountId = console.readLong("Enter account ID: ");

        BankAccount account =
                accountService.unblockAccount(accountId);

        printer.printSuccess("Account successfully unblocked.");
        printer.printAccount(account);
    }
}