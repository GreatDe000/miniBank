package com.minibank.web;

import com.minibank.config.MiniBankContext;
import com.minibank.exception.DatabaseException;
import com.minibank.repository.jdbc.DatabaseConfig;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

public abstract class BaseServlet extends HttpServlet {

    private static final String CONTEXT_ATTRIBUTE = "miniBankContext";

    private DatabaseConfig config;

    @Override
    public void init() throws ServletException {

        Object attribute = getServletContext().getAttribute(
                AppContextListener.DATABASE_CONFIG_ATTRIBUTE
        );

        if (!(attribute instanceof DatabaseConfig databaseConfig)) {
            throw new ServletException(
                    "Database configuration is not initialized."
            );
        }

        config = databaseConfig;
    }

    @Override
    protected void service(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");

        try (MiniBankContext context = MiniBankContext.open(config)) {

            request.setAttribute(CONTEXT_ATTRIBUTE, context);

            super.service(request, response);

        } catch (SQLException | DatabaseException e) {
            throw new ServletException("Database operation failed.", e);

        } finally {
            request.removeAttribute(CONTEXT_ATTRIBUTE);
        }
    }

    protected MiniBankContext context(HttpServletRequest request) {
        return (MiniBankContext) request.getAttribute(CONTEXT_ATTRIBUTE);
    }

    protected Long parseId(String value) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("ID is required.");
        }

        try {
            long id = Long.parseLong(value.trim());

            if (id <= 0) {
                throw new IllegalArgumentException("Invalid ID.");
            }

            return id;

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid ID.");
        }
    }

    protected BigDecimal parseAmount(String value) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Amount is required.");
        }

        try {
            return new BigDecimal(value.trim().replace(',', '.'));

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid amount.");
        }
    }

    protected void forward(
            HttpServletRequest request,
            HttpServletResponse response,
            String view
    ) throws ServletException, IOException {

        request.getRequestDispatcher(
                "/WEB-INF/views/" + view + ".jsp"
        ).forward(request, response);
    }

    protected void redirect(
            HttpServletRequest request,
            HttpServletResponse response,
            String path
    ) throws IOException {

        response.sendRedirect(request.getContextPath() + path);
    }
}