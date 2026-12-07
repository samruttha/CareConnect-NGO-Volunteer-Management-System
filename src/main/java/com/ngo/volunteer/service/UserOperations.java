package com.ngo.volunteer.service;

import com.ngo.volunteer.exception.InvalidInputException;
import com.ngo.volunteer.model.User;

public interface UserOperations {

    /**
     * Registers a new volunteer after performing server-side validation and BCrypt password hashing.
     */
    boolean register(User user) throws InvalidInputException;

    /**
     * Authenticates a volunteer using their email or username and password.
     */
    User login(String emailOrUsername, String password);

    /**
     * Retrieves safe profile details for a volunteer by their ID.
     */
    User getProfile(int userId);

    /**
     * Updates profile details (name, username, email) for an existing volunteer.
     */
    boolean updateProfile(int userId, String name, String username, String email) throws InvalidInputException;

    /**
     * Validates volunteer input fields and constraints.
     */
    void validateUser(User user) throws InvalidInputException;
}
