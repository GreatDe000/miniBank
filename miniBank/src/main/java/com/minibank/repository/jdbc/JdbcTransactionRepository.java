package com.minibank.repository.jdbc;

import com.minibank.entity.Transaction;
import com.minibank.entity.enums.TransactionType;
import com.minibank.repository.TransactionRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class JdbcTransactionRepository
        implements TransactionRepository {

    private final JdbcQueries queries;

    public JdbcTransactionRepository(JdbcQueries queries) {
        this.queries = queries;
    }

    @Override
    public Transaction save(Transaction transaction) {

        if (transaction.getId() != null) {

            Transaction existing = findById(transaction.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Unknown transaction ID"
                    ));

            if (!sameDetails(existing, transaction)) {
                throw new IllegalArgumentException(
                        "Transaction cannot be replaced"
                );
            }

            return transaction;
        }

        long id = queries.queryOne("""
                INSERT INTO bank_transactions
                    (from_account_id, to_account_id, amount, type, created_at)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """,
                row -> row.getLong("id"),
                transaction.getFromAccountId(),
                transaction.getToAccountId(),
                transaction.getAmount(),
                transaction.getType().name(),
                transaction.getCreatedAt()
        ).orElseThrow();

        transaction.assignId(id);

        return transaction;
    }

    @Override
    public Optional<Transaction> findById(Long id) {
        return queries.queryOne(
                "SELECT * FROM bank_transactions WHERE id = ?",
                this::map,
                id
        );
    }

    @Override
    public List<Transaction> findAllByAccountId(Long accountId) {

        Objects.requireNonNull(accountId, "Account ID is required");

        return queries.query("""
                SELECT * FROM bank_transactions
                WHERE from_account_id = ? OR to_account_id = ?
                ORDER BY id
                """,
                this::map,
                accountId,
                accountId
        );
    }

    @Override
    public List<Transaction> findAll() {
        return queries.query(
                "SELECT * FROM bank_transactions ORDER BY id",
                this::map
        );
    }

    private boolean sameDetails(
            Transaction first,
            Transaction second
    ) {
        return Objects.equals(
                first.getFromAccountId(),
                second.getFromAccountId()
        )
                && Objects.equals(
                first.getToAccountId(),
                second.getToAccountId()
        )
                && first.getAmount().compareTo(second.getAmount()) == 0
                && first.getType() == second.getType()
                && first.getCreatedAt().equals(second.getCreatedAt());
    }

    private Transaction map(ResultSet row) throws SQLException {

        Transaction transaction = new Transaction(
                row.getObject("from_account_id", Long.class),
                row.getObject("to_account_id", Long.class),
                row.getBigDecimal("amount"),
                TransactionType.valueOf(row.getString("type")),
                row.getObject("created_at", LocalDateTime.class)
        );

        transaction.assignId(row.getLong("id"));

        return transaction;
    }
}