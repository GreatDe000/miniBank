package com.minibank.ui.command.impl;

import com.minibank.entity.enums.TransactionType;
import com.minibank.service.TransactionService;
import com.minibank.ui.ConsoleHelper;
import com.minibank.ui.Printer;
import com.minibank.ui.command.Command;

public class FilterByTypeCommand implements Command {

    private final TransactionService transactionService;
    private final ConsoleHelper console;
    private final Printer printer;

    public FilterByTypeCommand(
            TransactionService transactionService,
            ConsoleHelper console,
            Printer printer
    ) {
        this.transactionService = transactionService;
        this.console = console;
        this.printer = printer;
    }

    @Override
    public void execute() {
        printer.printTitle("FILTER TRANSACTIONS BY TYPE");

        Long accountId = console.readLong("Enter account ID: ");

        printer.print("Available transaction types:");
        printer.print("DEPOSIT, WITHDRAWAL, TRANSFER");

        TransactionType type = console.readTransactionType(
                "Enter transaction type: "
        );

        printer.printTransactions(
                transactionService.getTransactionsByType(
                        accountId,
                        type
                )
        );
    }
}