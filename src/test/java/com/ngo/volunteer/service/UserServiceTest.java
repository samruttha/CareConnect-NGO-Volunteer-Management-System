package com.ngo.volunteer.service;

import com.ngo.volunteer.exception.InvalidInputException;
import com.ngo.volunteer.model.User;
import com.ngo.volunteer.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Phase 2 Academic Requirement Verification:
 * Structured service testing of UserOperations interface implementation, validation handling,
 * BCrypt password hashing, authentication flow, and legacy password migration.
 */
class UserServiceTest {

    private UserRepository userRepository;
    private UserService userService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @BeforeEach
    void setUp() {
        userRepository = Mockito.mock(UserRepository.class);
        userService = new UserService(userRepository);
    }

    @Test
    @DisplayName("Phase 2: Successful registration hashes password with BCrypt")
    void testSuccessfulRegistration() {
        when(userRepository.findByEmail(anyString())).thenReturn(null);
        when(userRepository.existsByUsername(anyString())).thenReturn(false);

        User user = new User("Priya Patel", "priya_p", "priya@careconnect.org", "Priya@Pass123");
        boolean result = userService.register(user);

        assertTrue(result, "Registration should succeed for valid details");
        verify(userRepository, times(1)).saveUser(user);

        // Verify password was hashed with BCrypt
        assertTrue(user.getPassword().startsWith("$2a$"), "Password should be hashed using BCrypt");
        assertTrue(passwordEncoder.matches("Priya@Pass123", user.getPassword()));
    }

    @Test
    @DisplayName("Phase 2: Duplicate email is rejected with InvalidInputException")
    void testDuplicateEmailRejection() {
        User existing = new User(1, "Existing Volunteer", "existing_v", "priya@careconnect.org");
        when(userRepository.findByEmail("priya@careconnect.org")).thenReturn(existing);

        User newUser = new User("Priya Patel", "priya_p", "priya@careconnect.org", "Priya@Pass123");

        InvalidInputException ex = assertThrows(InvalidInputException.class, () -> userService.register(newUser));
        assertTrue(ex.getMessage().contains("already registered"));
        verify(userRepository, never()).saveUser(any());
    }

    @Test
    @DisplayName("Phase 2: Duplicate username is rejected with InvalidInputException")
    void testDuplicateUsernameRejection() {
        when(userRepository.findByEmail(anyString())).thenReturn(null);
        when(userRepository.existsByUsername("priya_p")).thenReturn(true);

        User newUser = new User("Priya Patel", "priya_p", "priya2@careconnect.org", "Priya@Pass123");

        InvalidInputException ex = assertThrows(InvalidInputException.class, () -> userService.register(newUser));
        assertTrue(ex.getMessage().contains("already taken"));
        verify(userRepository, never()).saveUser(any());
    }

    @Test
    @DisplayName("Phase 2: Authentication with valid BCrypt credentials succeeds")
    void testSuccessfulLogin() {
        String rawPassword = "Priya@Pass123";
        String hashedPassword = passwordEncoder.encode(rawPassword);
        User storedUser = new User(15, "Priya Patel", "priya_p", "priya@careconnect.org", hashedPassword);

        when(userRepository.findByEmail("priya@careconnect.org")).thenReturn(storedUser);

        User authenticated = userService.login("priya@careconnect.org", rawPassword);

        assertNotNull(authenticated, "Authentication should succeed with valid credentials");
        assertEquals("Priya Patel", authenticated.getName());
        assertEquals("priya_p", authenticated.getUsername());
        assertNull(authenticated.getPassword(), "Returned authenticated user object must not expose password");
    }

    @Test
    @DisplayName("Phase 2: Authentication with incorrect password fails and returns null")
    void testFailedLoginWrongPassword() {
        String hashedPassword = passwordEncoder.encode("Priya@Pass123");
        User storedUser = new User(15, "Priya Patel", "priya_p", "priya@careconnect.org", hashedPassword);

        when(userRepository.findByEmail("priya@careconnect.org")).thenReturn(storedUser);

        User authenticated = userService.login("priya@careconnect.org", "WrongPassword@123");

        assertNull(authenticated, "Authentication must return null for incorrect password");
    }

    @Test
    @DisplayName("Phase 2: Legacy plaintext password is automatically upgraded to BCrypt")
    void testLegacyPlaintextPasswordUpgrade() {
        String legacyPlaintext = "LegacySecret@123";
        User legacyUser = new User(20, "Legacy User", "legacy_u", "legacy@careconnect.org", legacyPlaintext);

        when(userRepository.findByEmail("legacy@careconnect.org")).thenReturn(legacyUser);

        User authenticated = userService.login("legacy@careconnect.org", legacyPlaintext);

        assertNotNull(authenticated, "Login should succeed for legacy password");
        verify(userRepository, times(1)).updatePassword(eq(20), anyString());
    }
}
