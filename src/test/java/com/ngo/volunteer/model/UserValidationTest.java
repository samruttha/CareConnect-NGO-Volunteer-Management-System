package com.ngo.volunteer.model;

import com.ngo.volunteer.exception.InvalidInputException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Phase 1 Academic Requirement Verification:
 * Comprehensive tests for the User model, field validations, constructors, and safe string methods.
 */
class UserValidationTest {

    @Test
    @DisplayName("Phase 1: Valid user entity passes all validations")
    void testValidUser() {
        User user = new User("Rahul Sharma", "rahul21", "rahul@example.com", "SecurePass@123");

        assertTrue(user.hasValidName(), "Valid name should pass");
        assertTrue(user.hasValidUsername(), "Valid username should pass");
        assertTrue(user.hasValidEmail(), "Valid email should pass");
        assertTrue(user.hasValidPassword(), "Valid password should pass");

        assertDoesNotThrow(user::validate, "Complete validation should succeed without exceptions");
    }

    @Test
    @DisplayName("Phase 1: Invalid name triggers InvalidInputException")
    void testInvalidName() {
        User user = new User("R", "rahul21", "rahul@example.com", "SecurePass@123");
        assertFalse(user.hasValidName());
        assertThrows(InvalidInputException.class, user::validate);

        User emptyNameUser = new User("   ", "rahul21", "rahul@example.com", "SecurePass@123");
        assertThrows(InvalidInputException.class, emptyNameUser::validate);
    }

    @Test
    @DisplayName("Phase 1: Invalid email format triggers InvalidInputException")
    void testInvalidEmail() {
        User user = new User("Rahul Sharma", "rahul21", "notanemail", "SecurePass@123");
        assertFalse(user.hasValidEmail());
        assertThrows(InvalidInputException.class, user::validate);
    }

    @Test
    @DisplayName("Phase 1: Weak or short passwords fail password validation")
    void testWeakPasswords() {
        // Less than 8 characters
        User shortPass = new User("Rahul Sharma", "rahul21", "rahul@example.com", "Pass@1");
        assertFalse(shortPass.hasValidPassword());
        assertThrows(InvalidInputException.class, shortPass::validate);

        // Missing uppercase
        User noUpper = new User("Rahul Sharma", "rahul21", "rahul@example.com", "password@123");
        assertFalse(noUpper.hasValidPassword());

        // Missing number
        User noDigit = new User("Rahul Sharma", "rahul21", "rahul@example.com", "Password@abc");
        assertFalse(noDigit.hasValidPassword());

        // Missing special character
        User noSpecial = new User("Rahul Sharma", "rahul21", "rahul@example.com", "Password123");
        assertFalse(noSpecial.hasValidPassword());
    }

    @Test
    @DisplayName("Phase 1: displayUser and toString mask passwords")
    void testPasswordMasking() {
        User user = new User(10, "Rahul Sharma", "rahul21", "rahul@example.com", "SuperSecret@123");
        String representation = user.toString();

        assertFalse(representation.contains("SuperSecret@123"), "Password must never be exposed in string representations");
        assertTrue(representation.contains("[PROTECTED]"));
    }

    @Test
    @DisplayName("Phase 1: Safe profile constructor sets null password")
    void testSafeProfileConstructor() {
        User safeUser = new User(101, "Aman Verma", "aman_v", "aman@careconnect.org");
        assertEquals(101, safeUser.getUserId());
        assertEquals("Aman Verma", safeUser.getName());
        assertEquals("aman_v", safeUser.getUsername());
        assertEquals("aman@careconnect.org", safeUser.getEmail());
        assertNull(safeUser.getPassword(), "Safe view must exclude password");
    }
}
