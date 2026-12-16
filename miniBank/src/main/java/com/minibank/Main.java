package com.minibank;

import com.minibank.repository.UserRepository;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.TransactionRepository;

import com.minibank.repository.impl.InMemoryUserRepository;
import com.minibank.repository.impl.InMemoryAccountRepository;
import com.minibank.repository.impl.InMemoryTransactionRepository;

import com.minibank.service.UserService;
import com.minibank.service.AccountService;
import com.minibank.service.BankingService;
import com.minibank.service.TransactionService;

import com.minibank.ui.ConsoleHelper;
import com.minibank.ui.Printer;
import com.minibank.ui.CommandFactory;
import com.minibank.ui.ConsoleMenu;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        UserRepository userRepository =
                new InMemoryUserRepository();

        AccountRepository accountRepository =
                new InMemoryAccountRepository();

        TransactionRepository transactionRepository =
                new InMemoryTransactionRepository();

        UserService userService =
                new UserService(userRepository);

        AccountService accountService =
                new AccountService(
                        accountRepository,
                        userRepository
                );

        BankingService bankingService =
                new BankingService(
                        accountRepository,
                        transactionRepository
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