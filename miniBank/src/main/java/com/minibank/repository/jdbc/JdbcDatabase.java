package com.minibank.repository.jdbc;

import com.minibank.exception.DatabaseException;
import com.minibank.repository.TransactionRunner;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.function.Supplier;

public class JdbcDatabase implements TransactionRunner {

    private final Connection connection;

    public JdbcDatabase(Connection connection) {
        this.connection = connection;
    }

    public void initializeSchema() {
        try (InputStream resource =
                     JdbcDatabase.class.getResourceAsStream("/schema.sql")) {

            if (resource == null) {
                throw new IllegalStateException(
                        "Missing database resource schema.sql"
                );
            }

            String schema = new String(
                    resource.readAllBytes(),
                    StandardCharsets.UTF_8
            );

            inTransaction(() -> {
                try (Statement statement = connection.createStatement()) {
                    statement.execute(schema);
                    return null;
                } catch (SQLException e) {
                    throw new DatabaseException(
                            "Could not run schema.sql.", e
                    );
                }
            });

        } catch (IOException | DatabaseException e) {
            throw new DatabaseException(
                    "Could not initialize the PostgreSQL database.", e
            );
        }
    }

    @Override
    public <T> T inTransaction(Supplier<T> operation) {
        try {
            connection.setAutoCommit(false);

            T result;

            try {
                result = operation.get();
                connection.commit();

            } catch (SQLException | RuntimeException | Error failure) {
                rollback(failure);
                throw failure;
            }

            connection.setAutoCommit(true);

            return result;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Could not complete the PostgreSQL transaction.", e
            );
        }
    }

    private void rollback(Throwable failure) {
        try {
            connection.rollback();
            connection.setAutoCommit(true);

        } catch (SQLException e) {
            failure.addSuppressed(e);

            try {
                connection.close();
            } catch (SQLException closeError) {
                failure.addSuppressed(closeError);
            }
        }
    }
}