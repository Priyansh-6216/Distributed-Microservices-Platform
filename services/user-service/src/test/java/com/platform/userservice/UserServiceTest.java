package com.platform.userservice;

import com.platform.userservice.dto.LoginDto;
import com.platform.userservice.dto.UserRegistrationDto;
import com.platform.userservice.dto.UserResponseDto;
import com.platform.userservice.exception.DuplicateResourceException;
import com.platform.userservice.exception.ResourceNotFoundException;
import com.platform.userservice.model.User;
import com.platform.userservice.model.UserRole;
import com.platform.userservice.repository.UserRepository;
import com.platform.userservice.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for UserService.
 * Tests business logic in isolation using Mockito.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private UserRegistrationDto registrationDto;
    private User sampleUser;

    @BeforeEach
    void setUp() {
        registrationDto = new UserRegistrationDto(
            "johndoe", "john@example.com", "password123",
            "John", "Doe", UserRole.CUSTOMER
        );

        sampleUser = new User("johndoe", "john@example.com", "password123",
                "John", "Doe", UserRole.CUSTOMER);
        sampleUser.setId(1L);
        sampleUser.setActive(true);
        sampleUser.setCreatedAt(LocalDateTime.now());
        sampleUser.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("Should register user successfully")
    void registerUser_Success() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);

        UserResponseDto response = userService.registerUser(registrationDto);

        assertNotNull(response);
        assertEquals("johndoe", response.getUsername());
        assertEquals("john@example.com", response.getEmail());
        assertEquals(UserRole.CUSTOMER, response.getRole());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when email exists")
    void registerUser_DuplicateEmail() {
        when(userRepository.existsByEmail("john@example.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> {
            userService.registerUser(registrationDto);
        });
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when username exists")
    void registerUser_DuplicateUsername() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByUsername("johndoe")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> {
            userService.registerUser(registrationDto);
        });
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should login successfully with valid credentials")
    void login_Success() {
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(sampleUser));

        LoginDto loginDto = new LoginDto("john@example.com", "password123");
        UserResponseDto response = userService.login(loginDto);

        assertNotNull(response);
        assertEquals("john@example.com", response.getEmail());
    }

    @Test
    @DisplayName("Should throw exception when login with wrong password")
    void login_WrongPassword() {
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(sampleUser));

        LoginDto loginDto = new LoginDto("john@example.com", "wrongpassword");
        assertThrows(IllegalArgumentException.class, () -> {
            userService.login(loginDto);
        });
    }

    @Test
    @DisplayName("Should throw exception when user not found on login")
    void login_UserNotFound() {
        when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        LoginDto loginDto = new LoginDto("unknown@example.com", "password123");
        assertThrows(ResourceNotFoundException.class, () -> {
            userService.login(loginDto);
        });
    }

    @Test
    @DisplayName("Should get user by ID")
    void getUserById_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));

        UserResponseDto response = userService.getUserById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("johndoe", response.getUsername());
    }

    @Test
    @DisplayName("Should throw exception when user ID not found")
    void getUserById_NotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            userService.getUserById(99L);
        });
    }

    @Test
    @DisplayName("Should return all users")
    void getAllUsers_Success() {
        User secondUser = new User("janedoe", "jane@example.com", "password456",
                "Jane", "Doe", UserRole.ADMIN);
        secondUser.setId(2L);
        secondUser.setActive(true);
        secondUser.setCreatedAt(LocalDateTime.now());
        secondUser.setUpdatedAt(LocalDateTime.now());

        when(userRepository.findAll()).thenReturn(Arrays.asList(sampleUser, secondUser));

        List<UserResponseDto> users = userService.getAllUsers();

        assertEquals(2, users.size());
        verify(userRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should update user successfully")
    void updateUser_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);

        UserRegistrationDto updateDto = new UserRegistrationDto(
            "johndoe_updated", "john@example.com", "newpassword",
            "John", "Updated", UserRole.CUSTOMER
        );

        UserResponseDto response = userService.updateUser(1L, updateDto);

        assertNotNull(response);
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should deactivate user on delete")
    void deleteUser_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);

        userService.deleteUser(1L);

        assertFalse(sampleUser.isActive());
        verify(userRepository, times(1)).save(sampleUser);
    }
}
