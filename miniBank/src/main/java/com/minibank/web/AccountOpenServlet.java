package com.minibank.web;

import com.minibank.exception.UserNotFoundException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/accounts/new")
public class AccountOpenServlet extends BaseServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        showForm(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        try {
            Long userId = parseId(request.getParameter("userId"));

            context(request).getAccountService().openAccount(userId);

            redirect(request, response, "/accounts");

        } catch (UserNotFoundException | IllegalArgumentException e) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

            request.setAttribute("error", e.getMessage());

            showForm(request, response);
        }
    }

    private void showForm(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setAttribute(
                "users",
                context(request).getUserService().getAllUsers()
        );

        request.setAttribute(
                "selectedUserId",
                request.getParameter("userId")
        );

        forward(request, response, "accounts/form");
    }
}