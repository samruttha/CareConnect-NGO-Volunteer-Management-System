package com.ngo.volunteer.config;

import com.ngo.volunteer.service.ActivityService;
import com.ngo.volunteer.service.AdminService;
import com.ngo.volunteer.service.UserService;
import com.ngo.volunteer.servlet.AdminDashboardServlet;
import com.ngo.volunteer.servlet.AdminLoginServlet;
import com.ngo.volunteer.servlet.AdminLogoutServlet;
import com.ngo.volunteer.servlet.AdminVolunteerServlet;
import com.ngo.volunteer.servlet.DashboardServlet;
import com.ngo.volunteer.servlet.LoginServlet;
import com.ngo.volunteer.servlet.LogoutServlet;
import com.ngo.volunteer.servlet.RegisterServlet;
import com.ngo.volunteer.servlet.VolunteerActivityServlet;
import com.ngo.volunteer.servlet.VolunteerProfileServlet;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ServletConfiguration {

    // 1. Volunteer Registration Servlet
    @Bean
    public ServletRegistrationBean<RegisterServlet> registerServlet(UserService userService) {
        ServletRegistrationBean<RegisterServlet> registration =
                new ServletRegistrationBean<>(new RegisterServlet(userService), "/phase4/register");
        registration.setName("registerServlet");
        return registration;
    }

    // 2. Volunteer Login Servlet
    @Bean
    public ServletRegistrationBean<LoginServlet> loginServlet(UserService userService) {
        ServletRegistrationBean<LoginServlet> registration =
                new ServletRegistrationBean<>(new LoginServlet(userService), "/phase4/login");
        registration.setName("loginServlet");
        return registration;
    }

    // 3. Volunteer Dashboard Servlet
    @Bean
    public ServletRegistrationBean<DashboardServlet> dashboardServlet(UserService userService, ActivityService activityService) {
        ServletRegistrationBean<DashboardServlet> registration =
                new ServletRegistrationBean<>(new DashboardServlet(userService, activityService), "/phase4/dashboard");
        registration.setName("dashboardServlet");
        return registration;
    }

    // 4. Volunteer Logout Servlet
    @Bean
    public ServletRegistrationBean<LogoutServlet> logoutServlet() {
        ServletRegistrationBean<LogoutServlet> registration =
                new ServletRegistrationBean<>(new LogoutServlet(), "/phase4/logout");
        registration.setName("logoutServlet");
        return registration;
    }

    // 5. Volunteer Profile Management Servlet
    @Bean
    public ServletRegistrationBean<VolunteerProfileServlet> volunteerProfileServlet(UserService userService) {
        ServletRegistrationBean<VolunteerProfileServlet> registration =
                new ServletRegistrationBean<>(new VolunteerProfileServlet(userService), "/volunteer/profile");
        registration.setName("volunteerProfileServlet");
        return registration;
    }

    // 6. Volunteer Activities Registration Servlet
    @Bean
    public ServletRegistrationBean<VolunteerActivityServlet> volunteerActivityServlet(ActivityService activityService) {
        ServletRegistrationBean<VolunteerActivityServlet> registration =
                new ServletRegistrationBean<>(new VolunteerActivityServlet(activityService), "/volunteer/activities");
        registration.setName("volunteerActivityServlet");
        return registration;
    }

    // 7. Admin Login Servlet
    @Bean
    public ServletRegistrationBean<AdminLoginServlet> adminLoginServlet(AdminService adminService) {
        ServletRegistrationBean<AdminLoginServlet> registration =
                new ServletRegistrationBean<>(new AdminLoginServlet(adminService), "/admin/login");
        registration.setName("adminLoginServlet");
        return registration;
    }

    // 8. Admin Dashboard Servlet
    @Bean
    public ServletRegistrationBean<AdminDashboardServlet> adminDashboardServlet(AdminService adminService) {
        ServletRegistrationBean<AdminDashboardServlet> registration =
                new ServletRegistrationBean<>(new AdminDashboardServlet(adminService), "/admin/dashboard");
        registration.setName("adminDashboardServlet");
        return registration;
    }

    // 9. Admin Volunteer Management Servlet (View, Search, Update, Delete)
    @Bean
    public ServletRegistrationBean<AdminVolunteerServlet> adminVolunteerServlet(AdminService adminService) {
        ServletRegistrationBean<AdminVolunteerServlet> registration =
                new ServletRegistrationBean<>(new AdminVolunteerServlet(adminService), "/admin/volunteers");
        registration.setName("adminVolunteerServlet");
        return registration;
    }

    // 10. Admin Logout Servlet
    @Bean
    public ServletRegistrationBean<AdminLogoutServlet> adminLogoutServlet() {
        ServletRegistrationBean<AdminLogoutServlet> registration =
                new ServletRegistrationBean<>(new AdminLogoutServlet(), "/admin/logout");
        registration.setName("adminLogoutServlet");
        return registration;
    }
}
