package com.minibank.ui;

import com.minibank.service.AccountService;
import com.minibank.service.BankingService;
import com.minibank.service.TransactionService;
import com.minibank.service.UserService;
import com.minibank.ui.command.Command;
import com.minibank.ui.command.impl.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class CommandFactory {

    private final Map<Integer, Command> commands =
            new HashMap<>();

    public CommandFactory(
            UserService userService,
            AccountService accountService,
            BankingService bankingService,
            TransactionService transactionService,
            ConsoleHelper console,
            Printer printer
    ) {

        commands.put(1, new RegisterUserCommand(
                userService, console, printer));

        commands.put(2, new UpdateUserCommand(
                userService, console, printer));

        commands.put(3, new FindUserCommand(
                userService, console, printer));

        commands.put(4, new ShowUsersCommand(
                userService, printer));

        commands.put(5, new OpenAccountCommand(
                accountService, console, printer));

        commands.put(6, new ShowAccountsCommand(
                accountService, console, printer));

        commands.put(7, new CheckBalanceCommand(
                accountService, console, printer));

        commands.put(8, new BlockAccountCommand(
                accountService, console, printer));

        commands.put(9, new UnblockAccountCommand(
                accountService, console, printer));

        commands.put(10, new CloseAccountCommand(
                accountService, console, printer));

        commands.put(11, new DepositCommand(
                bankingService, console, printer));

        commands.put(12, new WithdrawCommand(
                bankingService, console, printer));

        commands.put(13, new TransferCommand(
                bankingService, console, printer));

        commands.put(14, new ShowHistoryCommand(
                transactionService, console, printer));

        commands.put(15, new FilterByTypeCommand(
                transactionService, console, printer));

        commands.put(16, new FilterByPeriodCommand(
                transactionService, console, printer));

        commands.put(17, new ShowStatisticsCommand(
                accountService,
                transactionService,
                console,
                printer
        ));
    }

    public Optional<Command> getCommand(int option) {
        return Optional.ofNullable(commands.get(option));
    }
}