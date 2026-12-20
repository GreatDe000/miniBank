package com.minibank;

import com.minibank.config.MiniBankContext;
import com.minibank.exception.DatabaseException;
import com.minibank.repository.jdbc.DatabaseConfig;

import com.minibank.ui.ConsoleHelper;
import com.minibank.ui.Printer;
import com.minibank.ui.CommandFactory;
import com.minibank.ui.ConsoleMenu;

import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        try (MiniBankContext context =
                     MiniBankContext.open(DatabaseConfig.fromEnvironment())) {

            context.initializeSchema();

            runConsole(context);

        } catch (DatabaseException | SQLException e) {

            System.err.println("[ERROR] " + e.getMessage());

            System.err.println(
                    "Check PostgreSQL and the DB_URL, DB_USER, DB_PASSWORD settings."
            );

            System.exit(1);
        }
    }

    private static void runConsole(MiniBankContext context) {

        Printer printer = new Printer();

        try (Scanner scanner = new Scanner(System.in)) {

            ConsoleHelper console =
                    new ConsoleHelper(scanner, printer);

            CommandFactory commandFactory =
                    new CommandFactory(
                            context.getUserService(),
                            context.getAccountService(),
                            context.getBankingService(),
                            context.getTransactionService(),
                            console,
                            printer
                    );

            ConsoleMenu consoleMenu =
                    new ConsoleMenu(
                            console,
                            printer,
                            commandFactory
                    );

            consoleMenu.start();
        }
    }
}