package com.ngo.volunteer.servlet;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ngo.volunteer.exception.InvalidInputException;
import com.ngo.volunteer.model.ActivityRegistration;
import com.ngo.volunteer.service.ActivityService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class VolunteerActivityServlet extends HttpServlet {

    private final ActivityService activityService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public VolunteerActivityServlet(ActivityService activityService) {
        this.activityService = activityService;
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
        List<ActivityRegistration> list = activityService.getRegistrationsForUser(userId);

        objectMapper.writeValue(response.getWriter(), Map.of(
            "success", true,
            "registrations", list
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
            objectMapper.writeValue(response.getWriter(), Map.of("success", false, "message", "Please log in to manage activities."));
            return;
        }

        int userId = (Integer) session.getAttribute("loggedInUserId");

        String action = null;
        int activityId = 0;

        String contentType = request.getContentType();
        if (contentType != null && contentType.toLowerCase().contains("application/json")) {
            try {
                JsonNode data = objectMapper.readTree(request.getInputStream());
                if (data != null && data.isObject()) {
                    action = getText(data, "action");
                    if (data.has("activityId")) {
                        activityId = data.get("activityId").asInt();
                    }
                }
            } catch (Exception e) {
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Malformed JSON request.");
                return;
            }
        } else {
            action = request.getParameter("action");
            String actIdStr = request.getParameter("activityId");
            if (actIdStr != null) {
                try {
                    activityId = Integer.parseInt(actIdStr.trim());
                } catch (NumberFormatException ignored) {
                }
            }
        }

        if (action == null || activityId <= 0) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid activity action or activity ID.");
            return;
        }

        try {
            if ("register".equalsIgnoreCase(action)) {
                activityService.registerForActivity(userId, activityId);
                response.setStatus(HttpServletResponse.SC_OK);
                objectMapper.writeValue(response.getWriter(), Map.of(
                    "success", true,
                    "message", "Successfully registered for the activity!",
                    "activityId", activityId
                ));
            } else if ("cancel".equalsIgnoreCase(action)) {
                boolean cancelled = activityService.cancelRegistration(userId, activityId);
                if (cancelled) {
                    response.setStatus(HttpServletResponse.SC_OK);
                    objectMapper.writeValue(response.getWriter(), Map.of(
                        "success", true,
                        "message", "Registration successfully cancelled.",
                        "activityId", activityId
                    ));
                } else {
                    sendError(response, HttpServletResponse.SC_NOT_FOUND, "No active registration found to cancel.");
                }
            } else {
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Unknown action: " + action);
            }
        } catch (InvalidInputException e) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "A server error occurred. Please try again.");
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
