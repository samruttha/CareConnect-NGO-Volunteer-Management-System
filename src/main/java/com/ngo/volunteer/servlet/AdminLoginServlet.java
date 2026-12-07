package com.ngo.volunteer.servlet;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ngo.volunteer.model.Admin;
import com.ngo.volunteer.service.AdminService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Map;

public class AdminLoginServlet extends HttpServlet {

    private final AdminService adminService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AdminLoginServlet(AdminService adminService) {
        this.adminService = adminService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && Boolean.TRUE.equals(session.getAttribute("isAdmin"))) {
            response.sendRedirect(request.getContextPath() + "/admin/dashboard");
            return;
        }
        response.sendRedirect(request.getContextPath() + "/admin-login.html");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String usernameOrEmail = null;
        String password = null;

        String contentType = request.getContentType();
        if (contentType != null && contentType.toLowerCase().contains("application/json")) {
            try {
                JsonNode data = objectMapper.readTree(request.getInputStream());
                if (data != null && data.isObject()) {
                    usernameOrEmail = getText(data, "username");
                    if (usernameOrEmail == null) {
                        usernameOrEmail = getText(data, "email");
                    }
                    password = getText(data, "password");
                }
            } catch (Exception e) {
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Malformed JSON request.");
                return;
            }
        } else {
            usernameOrEmail = request.getParameter("username");
            if (usernameOrEmail == null) {
                usernameOrEmail = request.getParameter("email");
            }
            password = request.getParameter("password");
        }

        if (usernameOrEmail == null || usernameOrEmail.trim().isEmpty() || password == null || password.isEmpty()) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Please enter your administrator username and password.");
            return;
        }

        Admin admin = adminService.login(usernameOrEmail.trim(), password);

        if (admin == null) {
            sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Invalid administrator credentials.");
            return;
        }

        // Invalidate old session
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }

        // Create new admin session
        HttpSession session = request.getSession(true);
        session.setAttribute("adminId", admin.getAdminId());
        session.setAttribute("adminName", admin.getFullName());
        session.setAttribute("adminUsername", admin.getUsername());
        session.setAttribute("adminEmail", admin.getEmail());
        session.setAttribute("isAdmin", Boolean.TRUE);
        session.setAttribute("userRole", "ADMIN");
        session.setMaxInactiveInterval(30 * 60);

        String dashboardUrl = request.getContextPath() + "/admin/dashboard";

        objectMapper.writeValue(response.getWriter(), Map.of(
            "success", true,
            "message", "Admin authentication successful.",
            "adminName", admin.getFullName(),
            "redirectUrl", dashboardUrl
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
