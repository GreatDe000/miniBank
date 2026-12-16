package com.minibank.ui.command.impl;

import com.minibank.entity.User;
import com.minibank.service.UserService;
import com.minibank.ui.ConsoleHelper;
import com.minibank.ui.Printer;
import com.minibank.ui.command.Command;

public class FindUserCommand implements Command {

    private final UserService userService;
    private final ConsoleHelper console;
    private final Printer printer;

    public FindUserCommand(
            UserService userService,
            ConsoleHelper console,
            Printer printer
    ) {
        this.userService = userService;
        this.console = console;
        this.printer = printer;
    }

    @Override
    public void execute() {
        printer.printTitle("FIND CUSTOMER");

        printer.print("1. Find by ID");
        printer.print("2. Find by phone number");

        int choice = console.readInt("Select an option: ");

        User user;

        switch (choice) {
            case 1 -> {
                Long id = console.readLong("Enter customer ID: ");
                user = userService.getUserById(id);
            }

            case 2 -> {
                String phoneNumber = console.readNonEmptyString(
                        "Enter phone number: "
                );

                user = userService.getUserByPhoneNumber(
                        phoneNumber
                );
            }

            default -> {
                printer.printError("Unknown search option.");
                return;
            }
        }

        printer.printUser(user);
    }
}