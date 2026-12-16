package com.minibank.ui.command.impl;

import com.minibank.service.AccountService;
import com.minibank.ui.ConsoleHelper;
import com.minibank.ui.Printer;
import com.minibank.ui.command.Command;

import java.math.BigDecimal;

public class CheckBalanceCommand implements Command {

    private final AccountService accountService;
    private final ConsoleHelper console;
    private final Printer printer;

    public CheckBalanceCommand(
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
        printer.printTitle("CHECK BALANCE");

        Long accountId = console.readLong("Enter account ID: ");

        BigDecimal balance = accountService.getBalance(accountId);

        printer.print("Balance: " +
                balance.toPlainString() + " RUB");
    }
}