package com.ngo.volunteer.service;

import com.ngo.volunteer.exception.InvalidInputException;
import com.ngo.volunteer.model.ActivityRegistration;
import com.ngo.volunteer.model.Admin;
import com.ngo.volunteer.model.User;
import com.ngo.volunteer.repository.ActivityRepository;
import com.ngo.volunteer.repository.AdminRepository;
import com.ngo.volunteer.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    private final AdminRepository adminRepository;
    private final UserRepository userRepository;
    private final ActivityRepository activityRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AdminService(AdminRepository adminRepository,
                        UserRepository userRepository,
                        ActivityRepository activityRepository) {
        this.adminRepository = adminRepository;
        this.userRepository = userRepository;
        this.activityRepository = activityRepository;

        // Auto-seed default admin if none exists
        this.adminRepository.initDefaultAdmin(this.passwordEncoder);
    }

    public Admin login(String identifier, String rawPassword) {
        if (identifier == null || identifier.trim().isEmpty()
                || rawPassword == null || rawPassword.isEmpty()) {
            return null;
        }

        Admin admin = adminRepository.findByUsernameOrEmail(identifier.trim());
        if (admin != null && admin.getPassword() != null) {
            if (passwordEncoder.matches(rawPassword, admin.getPassword())) {
                return admin;
            }
        }

        return null;
    }

    public List<User> getAllVolunteers() {
        return userRepository.findAll();
    }

    public List<User> searchVolunteers(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllVolunteers();
        }
        return userRepository.search(keyword.trim());
    }

    public User getVolunteerById(int userId) {
        return userRepository.findById(userId);
    }

    public boolean updateVolunteer(int userId, String name, String username, String email) {
        if (name == null || name.trim().length() < 3) {
            throw new InvalidInputException("Full name must contain at least 3 characters.");
        }
        if (!name.trim().matches("^[A-Za-z ]+$")) {
            throw new InvalidInputException("Full name can contain only letters and spaces.");
        }

        if (username == null || username.trim().length() < 3) {
            throw new InvalidInputException("Username must contain at least 3 characters.");
        }

        if (email == null || !email.trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new InvalidInputException("Please enter a valid email address.");
        }

        String trimmedName = name.trim();
        String trimmedUsername = username.trim();
        String trimmedEmail = email.trim();

        if (userRepository.existsByUsernameExcluding(trimmedUsername, userId)) {
            throw new InvalidInputException("Username '" + trimmedUsername + "' is already taken by another volunteer.");
        }

        if (userRepository.existsByEmailExcluding(trimmedEmail, userId)) {
            throw new InvalidInputException("Email '" + trimmedEmail + "' is already registered with another account.");
        }

        User user = new User(userId, trimmedName, trimmedUsername, trimmedEmail);
        return userRepository.updateUser(user) > 0;
    }

    public boolean deleteVolunteer(int userId) {
        return userRepository.deleteUser(userId) > 0;
    }

    public Map<String, Integer> getDashboardStats() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("totalVolunteers", userRepository.countUsers());
        stats.put("totalActivities", activityRepository.countActivities());
        stats.put("totalRegistrations", activityRepository.countRegistrations());
        return stats;
    }

    public List<ActivityRegistration> getAllRegistrations() {
        return activityRepository.findAllRegistrations();
    }
}
