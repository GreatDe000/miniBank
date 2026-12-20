package com.minibank.ui;

import com.minibank.exception.AccountBlockedException;
import com.minibank.exception.AccountNotFoundException;
import com.minibank.exception.InsufficientFundsException;
import com.minibank.exception.InvalidAmountException;
import com.minibank.exception.UserNotFoundException;
import com.minibank.ui.command.Command;
import com.minibank.exception.DatabaseException;

import java.util.NoSuchElementException;
import java.util.Optional;

public class ConsoleMenu {

    private final ConsoleHelper console;
    private final Printer printer;
    private final CommandFactory commandFactory;

    public ConsoleMenu(
            ConsoleHelper console,
            Printer printer,
            CommandFactory commandFactory
    ) {
        this.console = console;
        this.printer = printer;
        this.commandFactory = commandFactory;
    }

    public void start() {
        printer.printTitle("WELCOME TO MINI BANK");

        try {
            while (true) {
                printMenu();

                int option = console.readInt(
                        "Select an option: "
                );

                if (option == 0) {
                    break;
                }

                Optional<Command> command =
                        commandFactory.getCommand(option);

                if (command.isEmpty()) {
                    printer.printError("Unknown menu option.");
                    continue;
                }

                try {
                    command.get().execute();

                } catch (UserNotFoundException
                         | AccountNotFoundException
                         | DatabaseException
                         | InsufficientFundsException
                         | AccountBlockedException
                         | InvalidAmountException
                         | IllegalArgumentException
                         | IllegalStateException e) {

                    printer.printError(e.getMessage());
                }
                printer.print("");
            }

        } catch (NoSuchElementException e) {
            printer.print("Input closed.");
        }

        printer.print("Thank you for using MiniBank!");
        printer.print("Goodbye!");
    }

    private void printMenu() {
        printer.printTitle("MINI BANK");

        printer.print("CUSTOMER MANAGEMENT");
        printer.print(" 1. Register customer");
        printer.print(" 2. Update customer");
        printer.print(" 3. Find customer");
        printer.print(" 4. Show all customers");

        printer.print("");

        printer.print("ACCOUNT MANAGEMENT");
        printer.print(" 5. Open account");
        printer.print(" 6. Show customer accounts");
        printer.print(" 7. Check balance");
        printer.print(" 8. Block account");
        printer.print(" 9. Unblock account");
        printer.print("10. Close account");

        printer.print("");

        printer.print("BANKING OPERATIONS");
        printer.print("11. Deposit money");
        printer.print("12. Withdraw money");
        printer.print("13. Transfer money");

        printer.print("");

        printer.print("TRANSACTION HISTORY");
        printer.print("14. Show transaction history");
        printer.print("15. Filter transactions by type");
        printer.print("16. Filter transactions by period");
        printer.print("17. Show account statistics");

        printer.print("");
        printer.print(" 0. Exit");

        printer.printSeparator();
    }
}