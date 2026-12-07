package com.ngo.volunteer.controller;

import com.ngo.volunteer.model.User;
import com.ngo.volunteer.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * UserController - REST API Controller
 * Provides RESTful endpoints for volunteer registration and login (JSON support).
 */
@RestController
@RequestMapping("/api/users")
@CrossOrigin
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody User user) {
        Map<String, Object> response = new HashMap<>();

        boolean registered = userService.register(user);

        if (registered) {
            response.put("success", true);
            response.put("message", "Registration successful! You can now sign in.");
            return ResponseEntity.ok(response);
        }

        response.put("success", false);
        response.put("message", "Registration could not be completed.");
        return ResponseEntity.badRequest().body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody User user) {
        Map<String, Object> response = new HashMap<>();

        String identifier = user.getEmail();
        if (identifier == null || identifier.trim().isEmpty()) {
            identifier = user.getUsername();
        }

        User loggedInUser = userService.login(identifier, user.getPassword());

        if (loggedInUser != null) {
            response.put("success", true);
            response.put("message", "Login successful!");
            response.put("userId", loggedInUser.getUserId());
            response.put("name", loggedInUser.getName());
            response.put("username", loggedInUser.getUsername());
            response.put("email", loggedInUser.getEmail());

            return ResponseEntity.ok(response);
        }

        response.put("success", false);
        response.put("message", "Invalid email/username or password.");
        return ResponseEntity.badRequest().body(response);
    }
}
