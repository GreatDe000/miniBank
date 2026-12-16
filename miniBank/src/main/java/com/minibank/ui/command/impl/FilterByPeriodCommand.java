package com.minibank.ui.command.impl;

import com.minibank.service.TransactionService;
import com.minibank.ui.ConsoleHelper;
import com.minibank.ui.Printer;
import com.minibank.ui.command.Command;

import java.time.LocalDate;

public class FilterByPeriodCommand implements Command {

    private final TransactionService transactionService;
    private final ConsoleHelper console;
    private final Printer printer;

    public FilterByPeriodCommand(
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
        printer.printTitle("FILTER TRANSACTIONS BY PERIOD");

        Long accountId = console.readLong("Enter account ID: ");

        LocalDate startDate = console.readDate(
                "Enter start date (YYYY-MM-DD): "
        );

        LocalDate endDate = console.readDate(
                "Enter end date (YYYY-MM-DD): "
        );

        printer.printTransactions(
                transactionService.getTransactionsByPeriod(
                        accountId,
                        startDate,
                        endDate
                )
        );
    }
}