package com.minibank.config;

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

import java.sql.Connection;
import java.sql.SQLException;

public final class MiniBankContext implements AutoCloseable {

    private final Connection connection;
    private final JdbcDatabase database;

    private final UserService userService;
    private final AccountService accountService;
    private final BankingService bankingService;
    private final TransactionService transactionService;

    private MiniBankContext(Connection connection) {
        this.connection = connection;

        database = new JdbcDatabase(connection);

        JdbcQueries queries = new JdbcQueries(connection);

        JdbcUserRepository userRepository =
                new JdbcUserRepository(queries);

        JdbcAccountRepository accountRepository =
                new JdbcAccountRepository(queries);

        JdbcTransactionRepository transactionRepository =
                new JdbcTransactionRepository(queries);

        userService = new UserService(userRepository);

        accountService = new AccountService(
                accountRepository,
                userRepository,
                database
        );

        bankingService = new BankingService(
                accountRepository,
                transactionRepository,
                database
        );

        transactionService = new TransactionService(
                transactionRepository,
                accountRepository
        );
    }

    public static MiniBankContext open(DatabaseConfig config) {
        Connection connection = config.connect();

        try {
            return new MiniBankContext(connection);
        } catch (RuntimeException | Error e) {
            try {
                connection.close();
            } catch (SQLException closeError) {
                e.addSuppressed(closeError);
            }

            throw e;
        }
    }

    public void initializeSchema() {
        database.initializeSchema();
    }

    public UserService getUserService() {
        return userService;
    }

    public AccountService getAccountService() {
        return accountService;
    }

    public BankingService getBankingService() {
        return bankingService;
    }

    public TransactionService getTransactionService() {
        return transactionService;
    }

    @Override
    public void close() throws SQLException {
        connection.close();
    }
}