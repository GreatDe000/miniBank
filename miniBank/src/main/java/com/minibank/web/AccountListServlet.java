package com.minibank.web;

import com.minibank.entity.BankAccount;
import com.minibank.exception.AccountNotFoundException;
import com.minibank.exception.UserNotFoundException;
import com.minibank.service.AccountService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/accounts")
public class AccountListServlet extends BaseServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        showAccounts(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        AccountService service = context(request).getAccountService();

        try {
            Long id = parseId(request.getParameter("id"));
            String action = request.getParameter("action");

            if ("block".equals(action)) {
                service.blockAccount(id);

            } else if ("unblock".equals(action)) {
                service.unblockAccount(id);

            } else if ("close".equals(action)) {
                service.closeAccount(id);

            } else {
                throw new IllegalArgumentException("Unknown action.");
            }

            redirect(request, response, "/accounts");

        } catch (AccountNotFoundException
                 | IllegalArgumentException
                 | IllegalStateException e) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("error", e.getMessage());

            showAccounts(request, response);
        }
    }

    private void showAccounts(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        AccountService service = context(request).getAccountService();

        String userId = request.getParameter("userId");

        List<BankAccount> accounts = List.of();

        try {
            if (userId == null || userId.isBlank()) {
                accounts = service.getAllAccounts();

            } else {
                accounts = service.getAccountsByUserId(
                        parseId(userId)
                );
            }

        } catch (UserNotFoundException | IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
        }

        request.setAttribute("accounts", accounts);
        request.setAttribute("selectedUserId", userId);

        request.setAttribute(
                "users",
                context(request).getUserService().getAllUsers()
        );

        forward(request, response, "accounts/list");
    }
}