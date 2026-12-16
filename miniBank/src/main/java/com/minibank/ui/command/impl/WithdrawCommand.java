package com.minibank.ui.command.impl;

import com.minibank.entity.Transaction;
import com.minibank.service.BankingService;
import com.minibank.ui.ConsoleHelper;
import com.minibank.ui.Printer;
import com.minibank.ui.command.Command;

import java.math.BigDecimal;

public class WithdrawCommand implements Command {

    private final BankingService bankingService;
    private final ConsoleHelper console;
    private final Printer printer;

    public WithdrawCommand(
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
        printer.printTitle("WITHDRAW MONEY");

        Long accountId = console.readLong("Enter account ID: ");

        BigDecimal amount = console.readAmount(
                "Enter withdrawal amount: "
        );

        Transaction transaction = bankingService.withdraw(
                accountId,
                amount
        );

        printer.printSuccess("Money successfully withdrawn.");
        printer.printTransaction(transaction);
    }
}