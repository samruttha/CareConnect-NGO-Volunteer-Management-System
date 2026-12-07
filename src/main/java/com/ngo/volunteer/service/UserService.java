package com.ngo.volunteer.service;

import com.ngo.volunteer.exception.InvalidInputException;
import com.ngo.volunteer.model.User;
import com.ngo.volunteer.repository.UserRepository;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Handles input validation, BCrypt password hashing, legacy password upgrade, and MySQL repository calls.
 */
@Service
public class UserService implements UserOperations {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public BCryptPasswordEncoder getPasswordEncoder() {
        return passwordEncoder;
    }

    @Override
    public void validateUser(User user) throws InvalidInputException {
        if (user == null) {
            throw new InvalidInputException("User details are required.");
        }
        user.validate();
    }

    @Override
    public boolean register(User user) throws InvalidInputException {
        // 1. Perform server-side validation
        validateUser(user);

        String trimmedName = user.getName().trim();
        String trimmedUsername = user.getUsername().trim();
        String trimmedEmail = user.getEmail().trim().toLowerCase();
        String rawPassword = user.getPassword();

        // 2. Check for duplicate email in MySQL
        if (userRepository.findByEmail(trimmedEmail) != null) {
            throw new InvalidInputException("This email address is already registered.");
        }

        // 3. Check for duplicate username in MySQL
        if (userRepository.existsByUsername(trimmedUsername)) {
            throw new InvalidInputException("This username is already taken.");
        }

        // 4. Store normalized fields and BCrypt-hashed password
        user.setName(trimmedName);
        user.setUsername(trimmedUsername);
        user.setEmail(trimmedEmail);
        user.setPassword(passwordEncoder.encode(rawPassword));

        userRepository.saveUser(user);
        return true;
    }

    @Override
    public User login(String emailOrUsername, String password) {
        if (emailOrUsername == null || emailOrUsername.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return null;
        }

        String identifier = emailOrUsername.trim();

        // Support authentication with either email or username
        User user = userRepository.findByEmail(identifier.toLowerCase());
        if (user == null) {
            user = userRepository.findByUsername(identifier);
        }

        if (user != null && user.getPassword() != null) {
            String storedPassword = user.getPassword();
            boolean passwordMatches = false;

            // Check standard BCrypt hash ($2a$, $2b$, $2y$)
            if (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$") || storedPassword.startsWith("$2y$")) {
                passwordMatches = passwordEncoder.matches(password, storedPassword);
            } else if (storedPassword.equals(password)) {
                // Safe migration strategy:
                // Legacy plaintext password detected! Validate and upgrade seamlessly to BCrypt.
                passwordMatches = true;
                String upgradedHash = passwordEncoder.encode(password);
                userRepository.updatePassword(user.getUserId(), upgradedHash);
                user.setPassword(upgradedHash);
                System.out.println("[CareConnect] Upgraded legacy password to BCrypt hash for user: " + user.getEmail());
            }

            if (passwordMatches) {
                // Return user object without sensitive password hash
                return new User(user.getUserId(), user.getName(), user.getUsername(), user.getEmail());
            }
        }

        return null;
    }

    @Override
    public User getProfile(int userId) {
        if (userId <= 0) {
            return null;
        }
        User user = userRepository.findById(userId);
        if (user != null) {
            // Never expose password hash in profile views
            user.setPassword(null);
        }
        return user;
    }

    @Override
    public boolean updateProfile(int userId, String name, String username, String email) throws InvalidInputException {
        if (userId <= 0) {
            throw new InvalidInputException("Invalid user ID.");
        }

        if (name == null || name.trim().length() < 3) {
            throw new InvalidInputException("Full name must contain at least 3 characters.");
        }
        if (!name.trim().matches("^[A-Za-z ]+$")) {
            throw new InvalidInputException("Full name can contain only letters and spaces.");
        }

        if (username == null || username.trim().length() < 3) {
            throw new InvalidInputException("Username must contain at least 3 characters.");
        }
        if (!username.trim().matches("^[A-Za-z0-9_.-]+$")) {
            throw new InvalidInputException("Username can contain only letters, numbers, dots, hyphens, and underscores.");
        }

        if (email == null || !email.trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new InvalidInputException("Please enter a valid email address.");
        }

        String trimmedName = name.trim();
        String trimmedUsername = username.trim();
        String trimmedEmail = email.trim().toLowerCase();

        if (userRepository.existsByUsernameExcluding(trimmedUsername, userId)) {
            throw new InvalidInputException("Username '" + trimmedUsername + "' is already taken by another volunteer.");
        }

        if (userRepository.existsByEmailExcluding(trimmedEmail, userId)) {
            throw new InvalidInputException("Email '" + trimmedEmail + "' is already registered with another account.");
        }

        User user = new User(userId, trimmedName, trimmedUsername, trimmedEmail);
        return userRepository.updateUser(user) > 0;
    }
}
