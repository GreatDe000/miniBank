package com.minibank.ui.command.impl;

import com.minibank.entity.User;
import com.minibank.service.UserService;
import com.minibank.ui.ConsoleHelper;
import com.minibank.ui.Printer;
import com.minibank.ui.command.Command;

public class UpdateUserCommand implements Command {

    private final UserService userService;
    private final ConsoleHelper console;
    private final Printer printer;

    public UpdateUserCommand(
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
        printer.printTitle("UPDATE CUSTOMER");

        Long userId = console.readLong("Enter customer ID: ");

        User existingUser = userService.getUserById(userId);
        printer.printUser(existingUser);

        String fullName = console.readNonEmptyString(
                "Enter new full name: "
        );

        String phoneNumber = console.readNonEmptyString(
                "Enter new phone number: "
        );

        User user = userService.updateUser(
                userId,
                fullName,
                phoneNumber
        );

        printer.printSuccess("Customer successfully updated.");
        printer.printUser(user);
    }
}