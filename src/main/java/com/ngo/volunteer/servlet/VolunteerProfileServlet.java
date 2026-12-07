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
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Map;

public class VolunteerProfileServlet extends HttpServlet {

    private final UserService userService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public VolunteerProfileServlet(UserService userService) {
        this.userService = userService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedInUserId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            objectMapper.writeValue(response.getWriter(), Map.of("success", false, "message", "Unauthorized."));
            return;
        }

        int userId = (Integer) session.getAttribute("loggedInUserId");
        User user = userService.getProfile(userId);

        if (user == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            objectMapper.writeValue(response.getWriter(), Map.of("success", false, "message", "User not found."));
            return;
        }

        objectMapper.writeValue(response.getWriter(), Map.of(
            "success", true,
            "userId", user.getUserId(),
            "name", user.getName(),
            "username", user.getUsername(),
            "email", user.getEmail()
        ));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedInUserId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            objectMapper.writeValue(response.getWriter(), Map.of("success", false, "message", "Please log in to update your profile."));
            return;
        }

        int userId = (Integer) session.getAttribute("loggedInUserId");

        String name = null;
        String username = null;
        String email = null;

        String contentType = request.getContentType();
        if (contentType != null && contentType.toLowerCase().contains("application/json")) {
            try {
                JsonNode data = objectMapper.readTree(request.getInputStream());
                if (data != null && data.isObject()) {
                    name = getText(data, "name");
                    username = getText(data, "username");
                    email = getText(data, "email");
                }
            } catch (Exception e) {
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Malformed JSON profile request.");
                return;
            }
        } else {
            name = request.getParameter("name");
            username = request.getParameter("username");
            email = request.getParameter("email");
        }

        try {
            userService.updateProfile(userId, name, username, email);

            // Update session attributes
            session.setAttribute("loggedInUserName", name.trim());
            session.setAttribute("loggedInUserUsername", username.trim());
            session.setAttribute("loggedInUserEmail", email.trim());

            response.setStatus(HttpServletResponse.SC_OK);
            objectMapper.writeValue(response.getWriter(), Map.of(
                "success", true,
                "message", "Profile updated successfully!",
                "name", name.trim(),
                "username", username.trim(),
                "email", email.trim()
            ));
        } catch (InvalidInputException e) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to update profile. Please try again.");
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
