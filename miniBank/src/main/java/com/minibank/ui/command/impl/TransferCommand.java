package com.minibank.ui.command.impl;

import com.minibank.entity.Transaction;
import com.minibank.service.BankingService;
import com.minibank.ui.ConsoleHelper;
import com.minibank.ui.Printer;
import com.minibank.ui.command.Command;

import java.math.BigDecimal;

public class TransferCommand implements Command {

    private final BankingService bankingService;
    private final ConsoleHelper console;
    private final Printer printer;

    public TransferCommand(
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
        printer.printTitle("TRANSFER MONEY");

        Long fromAccountId = console.readLong(
                "Enter sender account ID: "
        );

        Long toAccountId = console.readLong(
                "Enter receiver account ID: "
        );

        BigDecimal amount = console.readAmount(
                "Enter transfer amount: "
        );

        Transaction transaction = bankingService.transfer(
                fromAccountId,
                toAccountId,
                amount
        );

        printer.printSuccess("Money successfully transferred.");
        printer.printTransaction(transaction);
    }
}