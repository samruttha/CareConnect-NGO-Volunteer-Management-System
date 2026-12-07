package com.ngo.volunteer.servlet;

import com.ngo.volunteer.model.Activity;
import com.ngo.volunteer.model.ActivityRegistration;
import com.ngo.volunteer.model.User;
import com.ngo.volunteer.service.ActivityService;
import com.ngo.volunteer.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

public class DashboardServlet extends HttpServlet {

    private final UserService userService;
    private final ActivityService activityService;

    public DashboardServlet(UserService userService, ActivityService activityService) {
        this.userService = userService;
        this.activityService = activityService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Prevent browser caching of protected dashboard
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("loggedInUserId") == null) {
            response.sendRedirect(request.getContextPath() + "/index.html?loginRequired=true");
            return;
        }

        int userId = (Integer) session.getAttribute("loggedInUserId");
        User user = userService.getProfile(userId);

        if (user == null) {
            // Incase user was deleted from DB while logged in
            session.invalidate();
            response.sendRedirect(request.getContextPath() + "/index.html?loginRequired=true");
            return;
        }

        // Keep session updated with any changes
        session.setAttribute("loggedInUserName", user.getName());
        session.setAttribute("loggedInUserUsername", user.getUsername());
        session.setAttribute("loggedInUserEmail", user.getEmail());

        List<Activity> activities = activityService.getAllActivities();
        List<ActivityRegistration> registrations = activityService.getRegistrationsForUser(userId);

        request.setAttribute("user", user);
        request.setAttribute("userId", user.getUserId());
        request.setAttribute("userName", user.getName());
        request.setAttribute("userUsername", user.getUsername());
        request.setAttribute("userEmail", user.getEmail());
        request.setAttribute("activities", activities);
        request.setAttribute("registrations", registrations);

        request.getRequestDispatcher("/WEB-INF/jsp/dashboard.jsp").forward(request, response);
    }
}
