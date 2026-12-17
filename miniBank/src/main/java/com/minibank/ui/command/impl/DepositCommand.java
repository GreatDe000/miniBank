package com.minibank.ui.command.impl;

import com.minibank.entity.Transaction;
import com.minibank.service.BankingService;
import com.minibank.ui.ConsoleHelper;
import com.minibank.ui.Printer;
import com.minibank.ui.command.Command;

import java.math.BigDecimal;

public class DepositCommand implements Command {

    private final BankingService bankingService;
    private final ConsoleHelper console;
    private final Printer printer;

    public DepositCommand(
            BankingService bankingService,
            ConsoleHelper console,
            Printer printer
    ) {
        this.bankingService = bankingService;
        this.console = console;
        this.printer = printer;
    }

    @Override
    public void execute() {
        printer.printTitle("DEPOSIT MONEY");

        Long accountId = console.readLong("Enter account ID: ");

        BigDecimal amount = console.readAmount(
                "Enter deposit amount: "
        );

        Transaction transaction = bankingService.deposit(
                accountId,
                amount
        );

        printer.printSuccess("Money successfully deposited.");
        printer.printTransaction(transaction);
    }
}