package com.minibank.ui.command.impl;

import com.minibank.service.TransactionService;
import com.minibank.ui.ConsoleHelper;
import com.minibank.ui.Printer;
import com.minibank.ui.command.Command;

public class ShowHistoryCommand implements Command {

    private final TransactionService transactionService;
    private final ConsoleHelper console;
    private final Printer printer;

    public ShowHistoryCommand(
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
        printer.printTitle("TRANSACTION HISTORY");

        Long accountId = console.readLong("Enter account ID: ");

        printer.printTransactions(
                transactionService
                        .getTransactionsByAccountId(accountId)
        );
    }
}