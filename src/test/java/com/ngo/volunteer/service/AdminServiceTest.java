package com.ngo.volunteer.service;

import com.ngo.volunteer.model.Admin;
import com.ngo.volunteer.repository.ActivityRepository;
import com.ngo.volunteer.repository.AdminRepository;
import com.ngo.volunteer.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * Admin Panel & Service Testing:
 * Verifies admin authentication, BCrypt verification, and volunteer administrative operations.
 */
class AdminServiceTest {

    private AdminRepository adminRepository;
    private UserRepository userRepository;
    private ActivityRepository activityRepository;
    private AdminService adminService;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @BeforeEach
    void setUp() {
        adminRepository = Mockito.mock(AdminRepository.class);
        userRepository = Mockito.mock(UserRepository.class);
        activityRepository = Mockito.mock(ActivityRepository.class);
        adminService = new AdminService(adminRepository, userRepository, activityRepository);
    }

    @Test
    @DisplayName("Admin: Valid administrator credentials successfully authenticate")
    void testAdminAuthenticationSuccess() {
        String rawPassword = "Admin@123CareConnect";
        String hashed = encoder.encode(rawPassword);
        Admin admin = new Admin(1, "admin", "admin@careconnect.org", "CareConnect Admin", null);
        admin.setPassword(hashed);

        when(adminRepository.findByUsernameOrEmail("admin")).thenReturn(admin);

        Admin result = adminService.login("admin", rawPassword);

        assertNotNull(result);
        assertEquals("CareConnect Admin", result.getFullName());
    }

    @Test
    @DisplayName("Admin: Invalid administrator credentials fail authentication")
    void testAdminAuthenticationFailure() {
        String hashed = encoder.encode("Admin@123CareConnect");
        Admin admin = new Admin(1, "admin", "admin@careconnect.org", "CareConnect Admin", null);
        admin.setPassword(hashed);

        when(adminRepository.findByUsernameOrEmail("admin")).thenReturn(admin);

        Admin result = adminService.login("admin", "WrongPass123");

        assertNull(result);
    }
}
