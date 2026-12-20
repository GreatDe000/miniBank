package com.minibank.web;

import com.minibank.entity.User;
import com.minibank.exception.UserNotFoundException;
import com.minibank.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/users")
public class UserListServlet extends BaseServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        UserService service = context(request).getUserService();

        String query = request.getParameter("query");

        List<User> users = List.of();

        try {
            if (query == null || query.isBlank()) {
                users = service.getAllUsers();

            } else if (query.trim().startsWith("+")) {
                users = List.of(
                        service.getUserByPhoneNumber(query)
                );

            } else {
                users = List.of(
                        service.getUserById(parseId(query))
                );
            }

        } catch (UserNotFoundException | IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
        }

        request.setAttribute("users", users);
        request.setAttribute("query", query);

        forward(request, response, "users/list");
    }
}