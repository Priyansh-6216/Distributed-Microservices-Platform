package com.platform.userservice.service;

import com.platform.userservice.dto.LoginDto;
import com.platform.userservice.dto.UserRegistrationDto;
import com.platform.userservice.dto.UserResponseDto;
import com.platform.userservice.exception.DuplicateResourceException;
import com.platform.userservice.exception.ResourceNotFoundException;
import com.platform.userservice.factory.UserFactory;
import com.platform.userservice.model.User;
import com.platform.userservice.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for User operations.
 * Uses Factory Pattern for user creation and Repository Pattern for data access.
 */
@Service
@Transactional
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Register a new user using the Factory Pattern.
     */
    public UserResponseDto registerUser(UserRegistrationDto registrationDto) {
        logger.info("Registering new user with email: {}", registrationDto.getEmail());

        // Check for duplicate email
        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new DuplicateResourceException("User", "email", registrationDto.getEmail());
        }

        // Check for duplicate username
        if (userRepository.existsByUsername(registrationDto.getUsername())) {
            throw new DuplicateResourceException("User", "username", registrationDto.getUsername());
        }

        // Use Factory Pattern to create user based on role
        User user = UserFactory.createUser(
                registrationDto.getUsername(),
                registrationDto.getEmail(),
                registrationDto.getPassword(), // In production, encode password here
                registrationDto.getFirstName(),
                registrationDto.getLastName(),
                registrationDto.getRole()
        );

        if (registrationDto.getPhoneNumber() != null) {
            user.setPhoneNumber(registrationDto.getPhoneNumber());
        }

        User savedUser = userRepository.save(user);
        logger.info("User registered successfully with ID: {}", savedUser.getId());

        return mapToResponseDto(savedUser);
    }

    /**
     * Authenticate user login.
     */
    @Transactional(readOnly = true)
    public UserResponseDto login(LoginDto loginDto) {
        logger.info("Login attempt for email: {}", loginDto.getEmail());

        User user = userRepository.findByEmail(loginDto.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", loginDto.getEmail()));

        // In production, use BCrypt password matching
        if (!user.getPassword().equals(loginDto.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        if (!user.isActive()) {
            throw new IllegalArgumentException("Account is inactive");
        }

        logger.info("User logged in successfully: {}", user.getUsername());
        return mapToResponseDto(user);
    }

    /**
     * Get user by ID.
     */
    @Transactional(readOnly = true)
    public UserResponseDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        return mapToResponseDto(user);
    }

    /**
     * Get all users.
     */
    @Transactional(readOnly = true)
    public List<UserResponseDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    /**
     * Update user details.
     */
    public UserResponseDto updateUser(Long id, UserRegistrationDto updateDto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        // Check for email conflict
        if (!user.getEmail().equals(updateDto.getEmail()) && 
            userRepository.existsByEmail(updateDto.getEmail())) {
            throw new DuplicateResourceException("User", "email", updateDto.getEmail());
        }

        user.setUsername(updateDto.getUsername());
        user.setEmail(updateDto.getEmail());
        user.setFirstName(updateDto.getFirstName());
        user.setLastName(updateDto.getLastName());
        if (updateDto.getPhoneNumber() != null) {
            user.setPhoneNumber(updateDto.getPhoneNumber());
        }

        User updatedUser = userRepository.save(user);
        logger.info("User updated successfully: {}", updatedUser.getId());

        return mapToResponseDto(updatedUser);
    }

    /**
     * Delete (deactivate) a user.
     */
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        user.setActive(false);
        userRepository.save(user);
        logger.info("User deactivated: {}", id);
    }

    /**
     * Search users by name.
     */
    @Transactional(readOnly = true)
    public List<UserResponseDto> searchUsers(String query) {
        return userRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(query, query)
                .stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    /**
     * Maps User entity to UserResponseDto (excludes password).
     */
    private UserResponseDto mapToResponseDto(User user) {
        return new UserResponseDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole(),
                user.getPhoneNumber(),
                user.isActive(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
