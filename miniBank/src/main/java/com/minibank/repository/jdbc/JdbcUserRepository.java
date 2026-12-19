package com.minibank.repository.jdbc;

import com.minibank.entity.User;
import com.minibank.exception.DatabaseException;
import com.minibank.repository.UserRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class JdbcUserRepository implements UserRepository {

    private final JdbcQueries queries;

    public JdbcUserRepository(JdbcQueries queries) {
        this.queries = queries;
    }

    @Override
    public User save(User user) {
        try {
            if (user.getId() == null) {

                long id = queries.queryOne("""
                        INSERT INTO bank_users
                            (full_name, phone_number, created_at)
                        VALUES (?, ?, ?)
                        RETURNING id
                        """,
                        row -> row.getLong("id"),
                        user.getFullName(),
                        user.getPhoneNumber(),
                        user.getCreatedAt()
                ).orElseThrow();

                user.assignId(id);

            } else {

                int updated = queries.update("""
                        UPDATE bank_users
                        SET full_name = ?, phone_number = ?
                        WHERE id = ?
                        """,
                        user.getFullName(),
                        user.getPhoneNumber(),
                        user.getId()
                );

                if (updated == 0) {
                    throw new IllegalArgumentException("Unknown user ID");
                }
            }

            return user;

        } catch (DatabaseException e) {

            if (e.getCause() instanceof SQLException sqlError
                    && "23505".equals(sqlError.getSQLState())) {

                throw new IllegalArgumentException(
                        "Phone number is already registered", e
                );
            }

            throw e;
        }
    }

    @Override
    public Optional<User> findById(Long id) {
        return queries.queryOne(
                "SELECT * FROM bank_users WHERE id = ?",
                this::map,
                id
        );
    }

    @Override
    public Optional<User> findByPhoneNumber(String phoneNumber) {
        return queries.queryOne(
                "SELECT * FROM bank_users WHERE phone_number = ?",
                this::map,
                phoneNumber
        );
    }

    @Override
    public List<User> findAll() {
        return queries.query(
                "SELECT * FROM bank_users ORDER BY id",
                this::map
        );
    }

    @Override
    public boolean existsById(Long id) {
        return queries.queryOne(
                "SELECT 1 FROM bank_users WHERE id = ?",
                row -> true,
                id
        ).isPresent();
    }

    private User map(ResultSet row) throws SQLException {

        User user = new User(
                row.getString("full_name"),
                row.getString("phone_number"),
                row.getObject("created_at", LocalDateTime.class)
        );

        user.assignId(row.getLong("id"));

        return user;
    }
}