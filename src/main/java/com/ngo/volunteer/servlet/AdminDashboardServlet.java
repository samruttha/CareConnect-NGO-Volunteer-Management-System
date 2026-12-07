package com.ngo.volunteer.servlet;

import com.ngo.volunteer.model.ActivityRegistration;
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

public class AdminDashboardServlet extends HttpServlet {

    private final AdminService adminService;

    public AdminDashboardServlet(AdminService adminService) {
        this.adminService = adminService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Prevent browser caching
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        HttpSession session = request.getSession(false);

        // Server-side authentication & authorization check: verify user is an administrator
        if (session == null || !Boolean.TRUE.equals(session.getAttribute("isAdmin"))) {
            response.sendRedirect(request.getContextPath() + "/admin-login.html?unauthorized=true");
            return;
        }

        Map<String, Integer> stats = adminService.getDashboardStats();
        List<User> volunteers = adminService.getAllVolunteers();
        List<ActivityRegistration> registrations = adminService.getAllRegistrations();

        request.setAttribute("adminName", session.getAttribute("adminName"));
        request.setAttribute("adminUsername", session.getAttribute("adminUsername"));
        request.setAttribute("adminEmail", session.getAttribute("adminEmail"));
        request.setAttribute("stats", stats);
        request.setAttribute("volunteers", volunteers);
        request.setAttribute("registrations", registrations);

        request.getRequestDispatcher("/WEB-INF/jsp/admin-dashboard.jsp").forward(request, response);
    }
}
