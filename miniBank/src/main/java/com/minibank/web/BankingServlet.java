package com.minibank.web;

import com.minibank.entity.BankAccount;
import com.minibank.entity.Transaction;
import com.minibank.entity.enums.AccountStatus;

import com.minibank.exception.AccountBlockedException;
import com.minibank.exception.AccountNotFoundException;
import com.minibank.exception.InsufficientFundsException;
import com.minibank.exception.InvalidAmountException;

import com.minibank.service.BankingService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet("/operations")
public class BankingServlet extends BaseServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session != null) {
            request.setAttribute(
                    "message",
                    session.getAttribute("operationMessage")
            );

            session.removeAttribute("operationMessage");
        }

        showForm(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        BankingService service = context(request).getBankingService();

        try {
            String action = request.getParameter("action");

            BigDecimal amount = parseAmount(
                    request.getParameter("amount")
            );

            Transaction transaction;

            if ("deposit".equals(action)) {

                Long accountId = parseId(
                        request.getParameter("accountId")
                );

                transaction = service.deposit(accountId, amount);

            } else if ("withdraw".equals(action)) {

                Long accountId = parseId(
                        request.getParameter("accountId")
                );

                transaction = service.withdraw(accountId, amount);

            } else if ("transfer".equals(action)) {

                Long fromAccountId = parseId(
                        request.getParameter("fromAccountId")
                );

                Long toAccountId = parseId(
                        request.getParameter("toAccountId")
                );

                transaction = service.transfer(
                        fromAccountId,
                        toAccountId,
                        amount
                );

            } else {
                throw new IllegalArgumentException("Unknown operation.");
            }

            request.getSession().setAttribute(
                    "operationMessage",
                    "Операция №" + transaction.getId() +
                            " успешно выполнена."
            );

            redirect(request, response, "/operations");

        } catch (AccountNotFoundException
                 | AccountBlockedException
                 | InsufficientFundsException
                 | InvalidAmountException
                 | IllegalArgumentException
                 | IllegalStateException e) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

            request.setAttribute("error", e.getMessage());

            showForm(request, response);
        }
    }

    private void showForm(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        List<BankAccount> accounts = context(request)
                .getAccountService()
                .getAllAccounts()
                .stream()
                .filter(account ->
                        account.getStatus() == AccountStatus.ACTIVE)
                .toList();

        request.setAttribute("accounts", accounts);

        forward(request, response, "operations/form");
    }
}