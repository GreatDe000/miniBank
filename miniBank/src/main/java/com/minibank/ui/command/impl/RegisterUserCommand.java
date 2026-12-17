package com.minibank.ui.command.impl;

import com.minibank.entity.User;
import com.minibank.service.UserService;
import com.minibank.ui.ConsoleHelper;
import com.minibank.ui.Printer;
import com.minibank.ui.command.Command;

public class RegisterUserCommand implements Command {

    private final UserService userService;
    private final ConsoleHelper console;
    private final Printer printer;

    public RegisterUserCommand(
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
        printer.printTitle("REGISTER CUSTOMER");

        String fullName = console.readNonEmptyString(
                "Enter full name: "
        );

        String phoneNumber = console.readNonEmptyString(
                "Enter phone number: "
        );

        User user = userService.registerUser(
                fullName,
                phoneNumber
        );

        printer.printSuccess("Customer successfully registered.");
        printer.printUser(user);
    }
}