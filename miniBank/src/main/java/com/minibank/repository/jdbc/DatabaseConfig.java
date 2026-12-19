package com.minibank.repository.jdbc;

import com.minibank.exception.DatabaseException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public record DatabaseConfig(String url, String user, String password) {

    public static DatabaseConfig fromEnvironment() {
        return new DatabaseConfig(
                System.getenv().getOrDefault(
                        "DB_URL",
                        "jdbc:postgresql://localhost:5432/minibank"
                ),
                System.getenv().getOrDefault("DB_USER", "minibank"),
                System.getenv().getOrDefault("DB_PASSWORD", "")
        );
    }

    public Connection connect() {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new DatabaseException(
                    "Could not connect to PostgreSQL.", e
            );
        }
    }
}