package com.minibank.ui.command.impl;

import com.minibank.service.UserService;
import com.minibank.ui.Printer;
import com.minibank.ui.command.Command;

public class ShowUsersCommand implements Command {

    private final UserService userService;
    private final Printer printer;

    public ShowUsersCommand(
            UserService userService,
            Printer printer
    ) {
        this.userService = userService;
        this.printer = printer;
    }

    @Override
    public void execute() {
        printer.printTitle("ALL CUSTOMERS");

        printer.printUsers(userService.getAllUsers());
    }
}