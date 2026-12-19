package com.minibank.repository.jdbc;

import com.minibank.entity.BankAccount;
import com.minibank.entity.enums.AccountStatus;
import com.minibank.repository.AccountRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class JdbcAccountRepository implements AccountRepository {

    private final JdbcQueries queries;

    public JdbcAccountRepository(JdbcQueries queries) {
        this.queries = queries;
    }

    @Override
    public long nextAccountNumber() {
        return queries.queryOne(
                "SELECT nextval('bank_account_number_seq')",
                row -> row.getLong(1)
        ).orElseThrow();
    }

    @Override
    public BankAccount save(BankAccount account) {

        if (account.getId() == null) {

            long id = queries.queryOne("""
                    INSERT INTO bank_accounts
                        (user_id, account_number, balance, status, created_at)
                    VALUES (?, ?, ?, ?, ?)
                    RETURNING id
                    """,
                    row -> row.getLong("id"),
                    account.getUserId(),
                    account.getAccountNumber(),
                    account.getBalance(),
                    account.getStatus().name(),
                    account.getCreatedAt()
            ).orElseThrow();

            account.assignId(id);

        } else {

            int updated = queries.update("""
                    UPDATE bank_accounts
                    SET balance = ?, status = ?
                    WHERE id = ?
                    """,
                    account.getBalance(),
                    account.getStatus().name(),
                    account.getId()
            );

            if (updated == 0) {
                throw new IllegalArgumentException("Unknown account ID");
            }
        }

        return account;
    }

    @Override
    public Optional<BankAccount> findById(Long id) {
        return queries.queryOne(
                "SELECT * FROM bank_accounts WHERE id = ?",
                this::map,
                id
        );
    }

    @Override
    public Optional<BankAccount> findByIdForUpdate(Long id) {
        return queries.queryOne(
                "SELECT * FROM bank_accounts WHERE id = ? FOR UPDATE",
                this::map,
                id
        );
    }

    @Override
    public Optional<BankAccount> findByAccountNumber(String accountNumber) {
        return queries.queryOne(
                "SELECT * FROM bank_accounts WHERE account_number = ?",
                this::map,
                accountNumber
        );
    }

    @Override
    public List<BankAccount> findAllByUserId(Long userId) {
        return queries.query(
                "SELECT * FROM bank_accounts WHERE user_id = ? ORDER BY id",
                this::map,
                userId
        );
    }

    @Override
    public List<BankAccount> findAll() {
        return queries.query(
                "SELECT * FROM bank_accounts ORDER BY id",
                this::map
        );
    }

    @Override
    public boolean existsById(Long id) {
        return queries.queryOne(
                "SELECT 1 FROM bank_accounts WHERE id = ?",
                row -> true,
                id
        ).isPresent();
    }

    private BankAccount map(ResultSet row) throws SQLException {

        BankAccount account = new BankAccount(
                row.getLong("user_id"),
                row.getString("account_number"),
                row.getBigDecimal("balance"),
                AccountStatus.valueOf(row.getString("status")),
                row.getObject("created_at", LocalDateTime.class)
        );

        account.assignId(row.getLong("id"));

        return account;
    }
}