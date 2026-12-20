package com.minibank.web;

import com.minibank.entity.User;
import com.minibank.exception.UserNotFoundException;
import com.minibank.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet({"/users/new", "/users/edit"})
public class UserFormServlet extends BaseServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        boolean editing = isEditing(request);

        request.setAttribute("editing", editing);

        if (editing) {
            try {
                Long id = parseId(request.getParameter("id"));

                User user = context(request)
                        .getUserService()
                        .getUserById(id);

                request.setAttribute("id", user.getId());
                request.setAttribute("fullName", user.getFullName());
                request.setAttribute("phoneNumber", user.getPhoneNumber());

            } catch (UserNotFoundException e) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;

            } catch (IllegalArgumentException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
        }

        forward(request, response, "users/form");
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        UserService service = context(request).getUserService();

        boolean editing = isEditing(request);

        String id = request.getParameter("id");
        String fullName = request.getParameter("fullName");
        String phoneNumber = request.getParameter("phoneNumber");

        try {
            if (editing) {
                service.updateUser(
                        parseId(id),
                        fullName,
                        phoneNumber
                );

            } else {
                service.registerUser(fullName, phoneNumber);
            }

            redirect(request, response, "/users");

        } catch (UserNotFoundException | IllegalArgumentException e) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

            request.setAttribute("error", e.getMessage());
            request.setAttribute("editing", editing);
            request.setAttribute("id", id);
            request.setAttribute("fullName", fullName);
            request.setAttribute("phoneNumber", phoneNumber);

            forward(request, response, "users/form");
        }
    }

    private boolean isEditing(HttpServletRequest request) {
        return "/users/edit".equals(request.getServletPath());
    }
}