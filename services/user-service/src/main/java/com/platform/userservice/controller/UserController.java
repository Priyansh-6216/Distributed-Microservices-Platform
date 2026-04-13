package com.platform.userservice.controller;

import com.platform.userservice.dto.LoginDto;
import com.platform.userservice.dto.UserRegistrationDto;
import com.platform.userservice.dto.UserResponseDto;
import com.platform.userservice.service.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for User Service endpoints.
 * 
 * Exposes the following APIs:
 * - POST /api/users/register  → Register a new user
 * - POST /api/users/login     → User authentication
 * - GET  /api/users/{id}      → Get user by ID
 * - GET  /api/users           → List all users
 * - PUT  /api/users/{id}      → Update user
 * - DELETE /api/users/{id}    → Deactivate user
 */
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Register a new user.
     */
    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> registerUser(
            @Valid @RequestBody UserRegistrationDto registrationDto) {
        logger.info("POST /api/users/register - Registering user: {}", registrationDto.getUsername());
        UserResponseDto response = userService.registerUser(registrationDto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * User login.
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginDto loginDto) {
        logger.info("POST /api/users/login - Login attempt for: {}", loginDto.getEmail());
        UserResponseDto user = userService.login(loginDto);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Login successful");
        response.put("user", user);
        response.put("token", "jwt-token-placeholder-" + user.getId()); // Placeholder for JWT
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get user by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable Long id) {
        logger.info("GET /api/users/{} - Fetching user", id);
        UserResponseDto user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    /**
     * List all users.
     */
    @GetMapping
    public ResponseEntity<List<UserResponseDto>> getAllUsers() {
        logger.info("GET /api/users - Fetching all users");
        List<UserResponseDto> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    /**
     * Update user.
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDto> updateUser(
            @PathVariable Long id, @Valid @RequestBody UserRegistrationDto updateDto) {
        logger.info("PUT /api/users/{} - Updating user", id);
        UserResponseDto updatedUser = userService.updateUser(id, updateDto);
        return ResponseEntity.ok(updatedUser);
    }

    /**
     * Delete (deactivate) user.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Long id) {
        logger.info("DELETE /api/users/{} - Deactivating user", id);
        userService.deleteUser(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "User deactivated successfully");
        return ResponseEntity.ok(response);
    }

    /**
     * Search users by name.
     */
    @GetMapping("/search")
    public ResponseEntity<List<UserResponseDto>> searchUsers(@RequestParam String query) {
        logger.info("GET /api/users/search?query={} - Searching users", query);
        List<UserResponseDto> users = userService.searchUsers(query);
        return ResponseEntity.ok(users);
    }

    /**
     * Health check endpoint.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> response = new HashMap<>();
        response.put("service", "user-service");
        response.put("status", "UP");
        return ResponseEntity.ok(response);
    }
}
