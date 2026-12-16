package com.minibank.ui.command.impl;

import com.minibank.entity.BankAccount;
import com.minibank.service.AccountService;
import com.minibank.ui.ConsoleHelper;
import com.minibank.ui.Printer;
import com.minibank.ui.command.Command;

public class OpenAccountCommand implements Command {

    private final AccountService accountService;
    private final ConsoleHelper console;
    private final Printer printer;

    public OpenAccountCommand(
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
        printer.printTitle("OPEN BANK ACCOUNT");

        Long userId = console.readLong("Enter customer ID: ");

        BankAccount account = accountService.openAccount(userId);

        printer.printSuccess("Bank account successfully opened.");
        printer.printAccount(account);
    }
}