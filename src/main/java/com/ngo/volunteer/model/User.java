package com.ngo.volunteer.model;

import com.ngo.volunteer.exception.InvalidInputException;

public class User {

    private int userId;
    private String name;
    private String username;
    private String email;
    private String password;

    // Default Constructor
    public User() {
    }

    // Constructor without userId (Used for registration)
    public User(String name, String username, String email, String password) {
        this.name = name;
        this.username = username;
        this.email = email;
        this.password = password;
    }

    // Constructor with userId, excluding password (Used for safe profile and listing views)
    public User(int userId, String name, String username, String email) {
        this.userId = userId;
        this.name = name;
        this.username = username;
        this.email = email;
    }

    // Full Constructor
    public User(int userId, String name, String username, String email, String password) {
        this.userId = userId;
        this.name = name;
        this.username = username;
        this.email = email;
        this.password = password;
    }

    // Getter Methods
    public int getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    // Setter Methods
    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // Phase 1: Core String Validations
    public boolean hasValidName() {
        return name != null && name.trim().length() >= 3 && name.trim().matches("^[A-Za-z ]+$");
    }

    public boolean hasValidUsername() {
        return username != null && username.trim().length() >= 3 && username.trim().matches("^[A-Za-z0-9_.-]+$");
    }

    public boolean hasValidEmail() {
        return email != null && email.trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    public boolean hasValidPassword() {
        if (password == null || password.length() < 8) {
            return false;
        }
        boolean hasUpper = password.matches(".*[A-Z].*");
        boolean hasLower = password.matches(".*[a-z].*");
        boolean hasDigit = password.matches(".*[0-9].*");
        boolean hasSpecial = password.matches(".*[!@#$%^&*(),.?\":{}|<>_\\-+=/\\\\\\[\\];'`~].*");
        return hasUpper && hasLower && hasDigit && hasSpecial;
    }

    /**
     * Complete validation method throwing descriptive InvalidInputException
     */
    public void validate() throws InvalidInputException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException("Full name cannot be empty.");
        }
        if (!hasValidName()) {
            throw new InvalidInputException("Full name must contain at least 3 letters and contain only letters and spaces.");
        }
        if (username == null || username.trim().isEmpty()) {
            throw new InvalidInputException("Username cannot be empty.");
        }
        if (!hasValidUsername()) {
            throw new InvalidInputException("Username must contain at least 3 characters and no special whitespace.");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new InvalidInputException("Email cannot be empty.");
        }
        if (!hasValidEmail()) {
            throw new InvalidInputException("Please enter a valid email address.");
        }
        if (password == null || password.isEmpty()) {
            throw new InvalidInputException("Password cannot be empty.");
        }
        if (password.length() < 8) {
            throw new InvalidInputException("Password must contain at least 8 characters.");
        }
        if (!hasValidPassword()) {
            throw new InvalidInputException("Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character.");
        }
    }

    // Display User Details (Console/Viva Demonstration - Phase 1)
    public void displayUser() {
        System.out.println("\n----------------------------------");
        System.out.println(" CareConnect Volunteer Details");
        System.out.println("----------------------------------");
        System.out.println("User ID  : " + (userId > 0 ? userId : "Pending"));
        System.out.println("Name     : " + name);
        System.out.println("Username : @" + username);
        System.out.println("Email    : " + email);
        System.out.println("Password : [PROTECTED / NOT EXPOSED]");
        System.out.println("----------------------------------");
    }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", name='" + name + '\'' +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", password='[PROTECTED]'" +
                '}';
    }
}
