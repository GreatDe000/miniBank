package com.minibank.repository.jdbc;

import com.minibank.exception.DatabaseException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcQueries {

    private final Connection connection;

    public JdbcQueries(Connection connection) {
        this.connection = connection;
    }

    <T> Optional<T> queryOne(
            String sql,
            RowMapper<T> mapper,
            Object... parameters
    ) {
        return query(sql, mapper, parameters)
                .stream()
                .findFirst();
    }

    <T> List<T> query(
            String sql,
            RowMapper<T> mapper,
            Object... parameters
    ) {
        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            setParameters(statement, parameters);

            try (ResultSet rows = statement.executeQuery()) {

                List<T> result = new ArrayList<>();

                while (rows.next()) {
                    result.add(mapper.map(rows));
                }

                return result;
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "PostgreSQL query failed.", e
            );
        }
    }

    int update(String sql, Object... parameters) {

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            setParameters(statement, parameters);

            return statement.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseException(
                    "PostgreSQL update failed.", e
            );
        }
    }

    private void setParameters(
            PreparedStatement statement,
            Object[] parameters
    ) throws SQLException {

        for (int index = 0; index < parameters.length; index++) {
            statement.setObject(index + 1, parameters[index]);
        }
    }

    @FunctionalInterface
    interface RowMapper<T> {

        T map(ResultSet row) throws SQLException;
    }
}