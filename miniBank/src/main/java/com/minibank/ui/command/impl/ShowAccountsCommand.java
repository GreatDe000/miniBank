package com.minibank.ui.command.impl;

import com.minibank.service.AccountService;
import com.minibank.ui.ConsoleHelper;
import com.minibank.ui.Printer;
import com.minibank.ui.command.Command;

public class ShowAccountsCommand implements Command {

    private final AccountService accountService;
    private final ConsoleHelper console;
    private final Printer printer;

    public ShowAccountsCommand(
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
        printer.printTitle("CUSTOMER ACCOUNTS");

        Long userId = console.readLong("Enter customer ID: ");

        printer.printAccounts(
                accountService.getAccountsByUserId(userId)
        );
    }
}