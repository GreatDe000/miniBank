package com.minibank.web;

import com.minibank.config.MiniBankContext;
import com.minibank.exception.DatabaseException;
import com.minibank.repository.jdbc.DatabaseConfig;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.sql.DriverManager;
import java.sql.SQLException;

@WebListener
public class AppContextListener implements ServletContextListener {

    public static final String DATABASE_CONFIG_ATTRIBUTE =
            "databaseConfig";

    @Override
    public void contextInitialized(ServletContextEvent event) {

        DatabaseConfig config = DatabaseConfig.fromEnvironment();

        try {
            Class.forName("org.postgresql.Driver");

            try (MiniBankContext context = MiniBankContext.open(config)) {
                context.initializeSchema();
            }

            event.getServletContext().setAttribute(
                    DATABASE_CONFIG_ATTRIBUTE,
                    config
            );

        } catch (ClassNotFoundException | SQLException | DatabaseException e) {
            throw new IllegalStateException(
                    "Could not initialize MiniBank.", e
            );
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {

        event.getServletContext().removeAttribute(
                DATABASE_CONFIG_ATTRIBUTE
        );

        DriverManager.drivers()
                .filter(driver -> driver.getClass().getClassLoader()
                        == AppContextListener.class.getClassLoader())
                .forEach(driver -> {
                    try {
                        DriverManager.deregisterDriver(driver);
                    } catch (SQLException e) {
                        event.getServletContext().log(
                                "Could not deregister JDBC driver.", e
                        );
                    }
                });
    }
}