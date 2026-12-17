package com.minibank.ui;

import com.minibank.entity.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Scanner;

public class ConsoleHelper {

    private final Scanner scanner;
    private final Printer printer;

    public ConsoleHelper(Scanner scanner, Printer printer) {
        this.scanner = scanner;
        this.printer = printer;
    }

    public String readString(String message) {
        printer.printPrompt(message);

        return scanner.nextLine().trim();
    }

    public String readNonEmptyString(String message) {
        while (true) {
            String input = readString(message);

            if (!input.isBlank()) {
                return input;
            }

            printer.printError("Input cannot be empty.");
        }
    }

    public int readInt(String message) {
        while (true) {
            try {
                String input = readString(message);

                return Integer.parseInt(input);

            } catch (NumberFormatException e) {
                printer.printError("Enter a valid integer.");
            }
        }
    }

    public Long readLong(String message) {
        while (true) {
            try {
                String input = readString(message);
                long value = Long.parseLong(input);

                if (value <= 0) {
                    printer.printError(
                            "ID must be greater than zero."
                    );
                    continue;
                }

                return value;

            } catch (NumberFormatException e) {
                printer.printError("Enter a valid ID.");
            }
        }
    }

    public BigDecimal readAmount(String message) {
        while (true) {
            try {
                String input = readString(message)
                        .replace(',', '.');

                return new BigDecimal(input);

            } catch (NumberFormatException e) {
                printer.printError("Enter a valid amount.");
            }
        }
    }

    public LocalDate readDate(String message) {
        while (true) {
            try {
                String input = readString(message);

                return LocalDate.parse(input);

            } catch (DateTimeParseException e) {
                printer.printError(
                        "Invalid date. Use YYYY-MM-DD format."
                );
            }
        }
    }

    public TransactionType readTransactionType(String message) {
        while (true) {
            try {
                String input = readString(message)
                        .toUpperCase(Locale.ROOT);

                return TransactionType.valueOf(input);

            } catch (IllegalArgumentException e) {
                printer.printError(
                        "Available types: DEPOSIT, WITHDRAWAL, TRANSFER."
                );
            }
        }
    }
}