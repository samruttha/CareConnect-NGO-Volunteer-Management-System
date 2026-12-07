package com.ngo.volunteer.servlet;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ngo.volunteer.model.User;
import com.ngo.volunteer.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Map;

public class LoginServlet extends HttpServlet {

    private final UserService userService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public LoginServlet(UserService userService) {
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

        String email = null;
        String password = null;

        String contentType = request.getContentType();
        if (contentType != null && contentType.toLowerCase().contains("application/json")) {
            try {
                JsonNode data = objectMapper.readTree(request.getInputStream());
                if (data != null && data.isObject()) {
                    email = getText(data, "email");
                    if (email == null) {
                        email = getText(data, "username");
                    }
                    password = getText(data, "password");
                }
            } catch (Exception e) {
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Malformed JSON login request.");
                return;
            }
        } else {
            email = request.getParameter("email");
            if (email == null) {
                email = request.getParameter("username");
            }
            password = request.getParameter("password");
        }

        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Please provide your email/username and password.");
            return;
        }

        // Authenticate user
        User user = userService.login(email.trim(), password);

        if (user == null) {
            sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Invalid email or password.");
            return;
        }

        // Invalidate any existing session
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }

        // Create fresh session
        HttpSession session = request.getSession(true);
        session.setAttribute("loggedInUserId", user.getUserId());
        session.setAttribute("loggedInUserName", user.getName());
        session.setAttribute("loggedInUserUsername", user.getUsername());
        session.setAttribute("loggedInUserEmail", user.getEmail());
        session.setAttribute("userRole", "VOLUNTEER");
        session.setMaxInactiveInterval(30 * 60);

        String dashboardUrl = request.getContextPath() + "/phase4/dashboard";

        objectMapper.writeValue(response.getWriter(), Map.of(
            "success", true,
            "message", "Login successful.",
            "name", user.getName(),
            "username", user.getUsername() != null ? user.getUsername() : "",
            "email", user.getEmail(),
            "dashboardUrl", dashboardUrl
        ));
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
