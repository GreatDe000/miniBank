package com.minibank.web;

import com.minibank.entity.BankAccount;
import com.minibank.entity.Transaction;
import com.minibank.entity.enums.TransactionType;
import com.minibank.exception.AccountNotFoundException;
import com.minibank.service.TransactionService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

@WebServlet("/transactions")
public class TransactionListServlet extends BaseServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        TransactionService service =
                context(request).getTransactionService();

        List<BankAccount> accounts =
                context(request).getAccountService().getAllAccounts();

        String accountId = request.getParameter("accountId");
        String type = request.getParameter("type");
        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");

        List<Transaction> transactions = List.of();

        try {
            Long selectedId = accountId == null || accountId.isBlank()
                    ? null
                    : parseId(accountId);

            TransactionType selectedType = type == null || type.isBlank()
                    ? null
                    : TransactionType.valueOf(type);

            LocalDate start = parseDate(startDate);
            LocalDate end = parseDate(endDate);

            if ((start == null) != (end == null)) {
                throw new IllegalArgumentException(
                        "Необходимо указать обе даты."
                );
            }

            if (start != null && start.isAfter(end)) {
                throw new IllegalArgumentException(
                        "Начальная дата не может быть позже конечной."
                );
            }

            if (selectedId == null) {

                transactions = service.getAllTransactions();

            } else {

                transactions = service.getTransactionsByAccountId(
                        selectedId
                );

                request.setAttribute(
                        "income",
                        service.getTotalIncome(selectedId)
                );

                request.setAttribute(
                        "expenses",
                        service.getTotalExpenses(selectedId)
                );
            }

            if (selectedType != null) {

                transactions = transactions.stream()
                        .filter(transaction ->
                                transaction.getType() == selectedType)
                        .toList();
            }

            if (start != null && end != null) {

                transactions = transactions.stream()
                        .filter(transaction -> {
                            LocalDate date = transaction
                                    .getCreatedAt()
                                    .toLocalDate();

                            return !date.isBefore(start)
                                    && !date.isAfter(end);
                        })
                        .toList();
            }

        } catch (AccountNotFoundException
                 | IllegalArgumentException
                 | DateTimeParseException e) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("error", e.getMessage());
        }

        request.setAttribute("accounts", accounts);
        request.setAttribute("transactions", transactions);

        request.setAttribute("selectedAccountId", accountId);
        request.setAttribute("selectedType", type);
        request.setAttribute("startDate", startDate);
        request.setAttribute("endDate", endDate);

        request.setAttribute(
                "dateFormat",
                DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")
        );

        forward(request, response, "transactions/list");
    }

    private LocalDate parseDate(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return LocalDate.parse(value);
    }
}