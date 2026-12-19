package com.minibank.ui.command.impl;

import com.minibank.entity.BankAccount;
import com.minibank.service.AccountService;
import com.minibank.ui.ConsoleHelper;
import com.minibank.ui.Printer;
import com.minibank.ui.command.Command;

public class CloseAccountCommand implements Command {

    private final AccountService accountService;
    private final ConsoleHelper console;
    private final Printer printer;

    public CloseAccountCommand(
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
        printer.printTitle("CLOSE ACCOUNT");

        Long accountId = console.readLong("Enter account ID: ");

        BankAccount account =
                accountService.getAccountById(accountId);

        printer.printAccount(account);

        String confirmation = console.readString(
                "Close this account permanently? (yes/no): "
        );

        if (!confirmation.equalsIgnoreCase("yes")) {
            printer.print("Operation cancelled.");
            return;
        }

        accountService.closeAccount(accountId);

        BankAccount closedAccount = accountService.closeAccount(accountId);

        printer.printSuccess("Account successfully closed.");
        printer.printAccount(closedAccount);
    }
}