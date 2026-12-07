package com.ngo.volunteer.servlet;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ngo.volunteer.exception.InvalidInputException;
import com.ngo.volunteer.model.User;
import com.ngo.volunteer.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

public class RegisterServlet extends HttpServlet {

    private final UserService userService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public RegisterServlet(UserService userService) {
        this.userService = userService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/index.html");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String name = null;
        String username = null;
        String email = null;
        String password = null;
        String confirmPassword = null;

        String contentType = request.getContentType();
        if (contentType != null && contentType.toLowerCase().contains("application/json")) {
            try {
                JsonNode data = objectMapper.readTree(request.getInputStream());
                if (data != null && data.isObject()) {
                    name = getText(data, "name");
                    username = getText(data, "username");
                    email = getText(data, "email");
                    password = getText(data, "password");
                    confirmPassword = getText(data, "confirmPassword");
                }
            } catch (Exception e) {
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Malformed JSON request.");
                return;
            }
        } else {
            name = request.getParameter("name");
            username = request.getParameter("username");
            email = request.getParameter("email");
            password = request.getParameter("password");
            confirmPassword = request.getParameter("confirmPassword");
        }

        if (name == null || username == null || email == null || password == null) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Please provide all required registration fields.");
            return;
        }

        if (confirmPassword != null && !confirmPassword.isEmpty() && !confirmPassword.equals(password)) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Passwords do not match.");
            return;
        }

        try {
            User user = new User(name.trim(), username.trim(), email.trim(), password);
            userService.register(user);

            response.setStatus(HttpServletResponse.SC_CREATED);
            objectMapper.writeValue(response.getWriter(), Map.of(
                "success", true,
                "message", "Registration successful! You can now sign in to your account."
            ));
        } catch (InvalidInputException e) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "A database or server error occurred. Please try again.");
        }
    }

    private String getText(JsonNode data, String field) {
        JsonNode value = data.get(field);
        return (value == null || value.isNull()) ? null : value.asText();
    }

    private void sendError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        objectMapper.writeValue(response.getWriter(), Map.of(
            "success", false,
            "message", message
        ));
    }
}
