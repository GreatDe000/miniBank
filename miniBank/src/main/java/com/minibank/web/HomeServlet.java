package com.minibank.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet({"", "/home"})
public class HomeServlet extends BaseServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setAttribute(
                "userCount",
                context(request).getUserService().getAllUsers().size()
        );

        request.setAttribute(
                "accountCount",
                context(request).getAccountService().getAllAccounts().size()
        );

        forward(request, response, "home");
    }
}