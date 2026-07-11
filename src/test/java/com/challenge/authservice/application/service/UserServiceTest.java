package com.challenge.authservice.application.service;

import com.challenge.authservice.application.dto.UserResponse;
import com.challenge.authservice.application.port.out.UserRepositoryPort;
import com.challenge.authservice.domain.exception.UserNotFoundException;
import com.challenge.authservice.domain.model.Role;
import com.challenge.authservice.domain.model.RoleName;
import com.challenge.authservice.domain.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User(1L, "testuser", "test@test.com", "pass",
                Set.of(new Role(1L, RoleName.ROLE_USER)), true);
    }

    @Test
    void getAllUsers_shouldReturnListOfUsers() {
        when(userRepositoryPort.findAll()).thenReturn(List.of(user));

        List<UserResponse> result = userService.getAllUsers();

        assertEquals(1, result.size());
        assertEquals("testuser", result.get(0).getUsername());
    }

    @Test
    void getUserById_shouldReturnUser_whenFound() {
        when(userRepositoryPort.findById(1L)).thenReturn(Optional.of(user));

        UserResponse result = userService.getUserById(1L);

        assertEquals("testuser", result.getUsername());
        assertEquals("test@test.com", result.getEmail());
    }

    @Test
    void getUserById_shouldThrow_whenNotFound() {
        when(userRepositoryPort.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUserById(99L));
    }

    @Test
    void deleteUser_shouldDelete_whenUserExists() {
        when(userRepositoryPort.findById(1L)).thenReturn(Optional.of(user));
        doNothing().when(userRepositoryPort).deleteById(1L);

        assertDoesNotThrow(() -> userService.deleteUser(1L));
        verify(userRepositoryPort).deleteById(1L);
    }
}
