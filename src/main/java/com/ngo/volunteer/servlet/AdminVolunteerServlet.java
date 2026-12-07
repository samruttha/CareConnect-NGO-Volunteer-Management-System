package com.ngo.volunteer.servlet;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ngo.volunteer.exception.InvalidInputException;
import com.ngo.volunteer.model.User;
import com.ngo.volunteer.service.AdminService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class AdminVolunteerServlet extends HttpServlet {

    private final AdminService adminService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AdminVolunteerServlet(AdminService adminService) {
        this.adminService = adminService;
    }

    private boolean isAuthorizedAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && Boolean.TRUE.equals(session.getAttribute("isAdmin"));
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        if (!isAuthorizedAdmin(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            objectMapper.writeValue(response.getWriter(), Map.of("success", false, "message", "Forbidden: Admin access required."));
            return;
        }

        String search = request.getParameter("search");
        List<User> volunteers = (search != null && !search.trim().isEmpty())
                ? adminService.searchVolunteers(search.trim())
                : adminService.getAllVolunteers();

        objectMapper.writeValue(response.getWriter(), Map.of(
            "success", true,
            "volunteers", volunteers,
            "count", volunteers.size()
        ));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        if (!isAuthorizedAdmin(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            objectMapper.writeValue(response.getWriter(), Map.of("success", false, "message", "Forbidden: Admin access required."));
            return;
        }

        String action = null;
        int userId = 0;
        String name = null;
        String username = null;
        String email = null;

        String contentType = request.getContentType();
        if (contentType != null && contentType.toLowerCase().contains("application/json")) {
            try {
                JsonNode data = objectMapper.readTree(request.getInputStream());
                if (data != null && data.isObject()) {
                    action = getText(data, "action");
                    if (data.has("userId")) {
                        userId = data.get("userId").asInt();
                    }
                    name = getText(data, "name");
                    username = getText(data, "username");
                    email = getText(data, "email");
                }
            } catch (Exception e) {
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Malformed JSON request.");
                return;
            }
        } else {
            action = request.getParameter("action");
            String userIdStr = request.getParameter("userId");
            if (userIdStr != null) {
                try {
                    userId = Integer.parseInt(userIdStr.trim());
                } catch (NumberFormatException ignored) {
                }
            }
            name = request.getParameter("name");
            username = request.getParameter("username");
            email = request.getParameter("email");
        }

        if (action == null || userId <= 0) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Action and valid volunteer ID are required.");
            return;
        }

        try {
            if ("update".equalsIgnoreCase(action)) {
                adminService.updateVolunteer(userId, name, username, email);
                response.setStatus(HttpServletResponse.SC_OK);
                objectMapper.writeValue(response.getWriter(), Map.of(
                    "success", true,
                    "message", "Volunteer details updated successfully.",
                    "userId", userId
                ));
            } else if ("delete".equalsIgnoreCase(action)) {
                boolean deleted = adminService.deleteVolunteer(userId);
                if (deleted) {
                    response.setStatus(HttpServletResponse.SC_OK);
                    objectMapper.writeValue(response.getWriter(), Map.of(
                        "success", true,
                        "message", "Volunteer record deleted successfully.",
                        "userId", userId
                    ));
                } else {
                    sendError(response, HttpServletResponse.SC_NOT_FOUND, "Volunteer not found or already deleted.");
                }
            } else {
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Unknown action: " + action);
            }
        } catch (InvalidInputException e) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "A server error occurred while updating database: " + e.getMessage());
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
