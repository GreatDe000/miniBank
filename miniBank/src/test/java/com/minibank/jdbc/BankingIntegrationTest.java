package com.minibank.repository.jdbc;

import com.minibank.entity.BankAccount;
import com.minibank.entity.Transaction;
import com.minibank.entity.User;
import com.minibank.entity.enums.AccountStatus;
import com.minibank.entity.enums.TransactionType;
import com.minibank.exception.DatabaseException;
import com.minibank.service.AccountService;
import com.minibank.service.BankingService;
import com.minibank.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Tag("integration")
class BankingIntegrationTest {

    private Connection connection;
    private String schemaName;

    private JdbcQueries queries;
    private JdbcTransactionRepository transactionRepository;

    private UserService userService;
    private AccountService accountService;
    private BankingService bankingService;

    @BeforeEach
    void setUp() throws SQLException {

        String password = System.getenv("TEST_DB_PASSWORD");

        assertNotNull(password, "TEST_DB_PASSWORD is required");

        DatabaseConfig config = new DatabaseConfig(
                "jdbc:postgresql://127.0.0.1:15432/minibank_test",
                "minibank",
                password
        );

        connection = config.connect();

        queries = new JdbcQueries(connection);

        String databaseName = queries.queryOne(
                "SELECT current_database()",
                row -> row.getString(1)
        ).orElseThrow();

        assertEquals("minibank_test", databaseName);

        String name = "test_" +
                UUID.randomUUID().toString().replace("-", "");

        queries.update("CREATE SCHEMA " + name);

        schemaName = name;
        connection.setSchema(schemaName);

        JdbcDatabase database = new JdbcDatabase(connection);
        database.initializeSchema();

        JdbcUserRepository userRepository =
                new JdbcUserRepository(queries);

        JdbcAccountRepository accountRepository =
                new JdbcAccountRepository(queries);

        transactionRepository =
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
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (connection != null) {
            try (Connection currentConnection = connection) {
                if (schemaName != null && !currentConnection.isClosed()) {
                    try (Statement statement =
                                 currentConnection.createStatement()) {

                        statement.execute(
                                "DROP SCHEMA " + schemaName + " CASCADE"
                        );
                    }
                }
            }
        }
    }

    @Test
    void shouldSaveAndReadUserAndAccount() {
        User user = userService.registerUser(
                "Ivan Ivanov", "+79991234567"
        );

        BankAccount account = accountService.openAccount(user.getId());

        User savedUser = userService.getUserById(user.getId());

        BankAccount savedAccount =
                accountService.getAccountById(account.getId());

        assertNotNull(savedUser.getId());
        assertEquals("Ivan Ivanov", savedUser.getFullName());
        assertEquals("+79991234567", savedUser.getPhoneNumber());

        assertNotNull(savedAccount.getId());
        assertEquals(savedUser.getId(), savedAccount.getUserId());
        assertEquals("MB-000001", savedAccount.getAccountNumber());
        assertEquals(AccountStatus.ACTIVE, savedAccount.getStatus());

        assertBalance(account.getId(), "0.00");
    }

    @Test
    void shouldDepositMoneyAndSaveTransaction() {
        BankAccount account = createAccount("+79991234567");

        Transaction transaction = bankingService.deposit(
                account.getId(),
                new BigDecimal("500.00")
        );

        assertBalance(account.getId(), "500.00");

        Transaction savedTransaction = transactionRepository
                .findById(transaction.getId())
                .orElseThrow();

        assertEquals(TransactionType.DEPOSIT, savedTransaction.getType());
        assertNull(savedTransaction.getFromAccountId());
        assertEquals(account.getId(), savedTransaction.getToAccountId());
        assertEquals(
                new BigDecimal("500.00"),
                savedTransaction.getAmount().setScale(2)
        );

        assertEquals(1, transactionRepository.findAll().size());
    }

    @Test
    void shouldTransferMoneyBetweenAccounts() {
        BankAccount first = createAccount("+79991234567");
        BankAccount second = createAccount("+79997654321");

        bankingService.deposit(first.getId(), new BigDecimal("1000.00"));
        bankingService.deposit(second.getId(), new BigDecimal("200.00"));

        Transaction transaction = bankingService.transfer(
                first.getId(),
                second.getId(),
                new BigDecimal("300.00")
        );

        assertBalance(first.getId(), "700.00");
        assertBalance(second.getId(), "500.00");

        Transaction savedTransaction = transactionRepository
                .findById(transaction.getId())
                .orElseThrow();

        assertEquals(TransactionType.TRANSFER, savedTransaction.getType());
        assertEquals(first.getId(), savedTransaction.getFromAccountId());
        assertEquals(second.getId(), savedTransaction.getToAccountId());
        assertEquals(
                new BigDecimal("300.00"),
                savedTransaction.getAmount().setScale(2)
        );

        assertEquals(3, transactionRepository.findAll().size());
    }

    @Test
    void shouldRollbackTransferWhenDatabaseErrorOccurs()
            throws SQLException {

        BankAccount first = createAccount("+79991234567");
        BankAccount second = createAccount("+79997654321");

        bankingService.deposit(first.getId(), new BigDecimal("1000.00"));
        bankingService.deposit(second.getId(), new BigDecimal("200.00"));

        // Искусственно запрещаем сохранение переводов в БД.
        queries.update("""
                ALTER TABLE bank_transactions
                ADD CONSTRAINT test_reject_transfer
                CHECK (type <> 'TRANSFER')
                """);

        DatabaseException exception = assertThrows(
                DatabaseException.class,
                () -> bankingService.transfer(
                        first.getId(),
                        second.getId(),
                        new BigDecimal("300.00")
                )
        );

        SQLException cause = assertInstanceOf(
                SQLException.class,
                exception.getCause()
        );

        assertEquals("23514", cause.getSQLState());

        // Балансы должны остаться прежними.
        assertBalance(first.getId(), "1000.00");
        assertBalance(second.getId(), "200.00");

        // В истории должны остаться только два пополнения.
        assertEquals(2, transactionRepository.findAll().size());

        assertTrue(connection.getAutoCommit());
    }

    private BankAccount createAccount(String phoneNumber) {
        User user = userService.registerUser(
                "Test User", phoneNumber
        );

        return accountService.openAccount(user.getId());
    }

    private void assertBalance(Long accountId, String expected) {
        assertEquals(
                new BigDecimal(expected),
                accountService.getBalance(accountId).setScale(2)
        );
    }
}