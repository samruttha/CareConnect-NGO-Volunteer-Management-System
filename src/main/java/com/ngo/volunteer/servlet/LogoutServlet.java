
package com.ngo.volunteer.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Map;

public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        // Prevent the logout response from being cached.
        response.setHeader(
            "Cache-Control",
            "no-cache, no-store, must-revalidate, private"
        );
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        // Invalidate the existing session without creating a new one.
        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        // Return JSON because dashboard.jsp uses fetch() for logout.
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setStatus(HttpServletResponse.SC_OK);

        objectMapper.writeValue(
            response.getWriter(),
            Map.of(
                "success", true,
                "message", "You have been logged out successfully."
            )
        );
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        response.setHeader(
            "Cache-Control",
            "no-cache, no-store, must-revalidate, private"
        );
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        // Also invalidate the session if the logout URL is opened directly.
        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        response.sendRedirect(
            request.getContextPath() + "/index.html?loggedOut=true"
        );
    }
}
