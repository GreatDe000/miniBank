package com.minibank;

import com.minibank.exception.DatabaseException;

import com.minibank.repository.UserRepository;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.TransactionRepository;

import com.minibank.repository.jdbc.DatabaseConfig;
import com.minibank.repository.jdbc.JdbcDatabase;
import com.minibank.repository.jdbc.JdbcQueries;
import com.minibank.repository.jdbc.JdbcUserRepository;
import com.minibank.repository.jdbc.JdbcAccountRepository;
import com.minibank.repository.jdbc.JdbcTransactionRepository;

import com.minibank.service.UserService;
import com.minibank.service.AccountService;
import com.minibank.service.BankingService;
import com.minibank.service.TransactionService;

import com.minibank.ui.ConsoleHelper;
import com.minibank.ui.Printer;
import com.minibank.ui.CommandFactory;
import com.minibank.ui.ConsoleMenu;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        try (Connection connection =
                     DatabaseConfig.fromEnvironment().connect()) {

            JdbcDatabase database = new JdbcDatabase(connection);

            database.initializeSchema();

            JdbcQueries queries = new JdbcQueries(connection);

            runConsole(database, queries);

        } catch (DatabaseException | SQLException e) {

            System.err.println("[ERROR] " + e.getMessage());

            System.err.println(
                    "Check PostgreSQL and the DB_URL, DB_USER, DB_PASSWORD settings."
            );

            System.exit(1);
        }
    }

    private static void runConsole(
            JdbcDatabase database,
            JdbcQueries queries
    ) {
        UserRepository userRepository =
                new JdbcUserRepository(queries);

        AccountRepository accountRepository =
                new JdbcAccountRepository(queries);

        TransactionRepository transactionRepository =
                new JdbcTransactionRepository(queries);

        UserService userService =
                new UserService(userRepository);

        AccountService accountService =
                new AccountService(
                        accountRepository,
                        userRepository,
                        database
                );

        BankingService bankingService =
                new BankingService(
                        accountRepository,
                        transactionRepository,
                        database
                );

        TransactionService transactionService =
                new TransactionService(
                        transactionRepository,
                        accountRepository
                );

        Printer printer = new Printer();

        try (Scanner scanner = new Scanner(System.in)) {

            ConsoleHelper console =
                    new ConsoleHelper(scanner, printer);

            CommandFactory commandFactory =
                    new CommandFactory(
                            userService,
                            accountService,
                            bankingService,
                            transactionService,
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