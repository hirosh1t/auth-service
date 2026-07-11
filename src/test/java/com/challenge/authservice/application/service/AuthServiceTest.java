package com.challenge.authservice.application.service;

import com.challenge.authservice.application.dto.LoginRequest;
import com.challenge.authservice.application.dto.RegisterRequest;
import com.challenge.authservice.application.dto.AuthResponse;
import com.challenge.authservice.application.port.out.RoleRepositoryPort;
import com.challenge.authservice.application.port.out.UserRepositoryPort;
import com.challenge.authservice.domain.exception.UserAlreadyExistsException;
import com.challenge.authservice.domain.model.Role;
import com.challenge.authservice.domain.model.RoleName;
import com.challenge.authservice.domain.model.User;
import com.challenge.authservice.infrastructure.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private RoleRepositoryPort roleRepositoryPort;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    private Role userRole;
    private User savedUser;

    @BeforeEach
    void setUp() {
        userRole = new Role(1L, RoleName.ROLE_USER);
        savedUser = new User(1L, "testuser", "test@test.com", "encodedPass", Set.of(userRole), true);
    }

    @Test
    void register_shouldReturnAuthResponse_whenUserIsNew() {
        RegisterRequest request = new RegisterRequest("testuser", "test@test.com", "password", null);

        when(userRepositoryPort.existsByUsername("testuser")).thenReturn(false);
        when(userRepositoryPort.existsByEmail("test@test.com")).thenReturn(false);
        when(roleRepositoryPort.findByName(RoleName.ROLE_USER)).thenReturn(Optional.of(userRole));
        when(passwordEncoder.encode("password")).thenReturn("encodedPass");
        when(userRepositoryPort.save(any(User.class))).thenReturn(savedUser);
        when(jwtUtil.generateToken(any())).thenReturn("mock-jwt-token");

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("mock-jwt-token", response.getToken());
        assertEquals("testuser", response.getUsername());
        assertEquals("test@test.com", response.getEmail());
        assertTrue(response.getRoles().contains(RoleName.ROLE_USER.name()));
    }

    @Test
    void register_shouldThrow_whenUsernameAlreadyExists() {
        RegisterRequest request = new RegisterRequest("testuser", "test@test.com", "password", null);

        when(userRepositoryPort.existsByUsername("testuser")).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class, () -> authService.register(request));
        verify(userRepositoryPort, never()).save(any());
    }

    @Test
    void login_shouldReturnAuthResponse_whenCredentialsAreValid() {
        LoginRequest request = new LoginRequest("testuser", "password");

        org.springframework.security.core.userdetails.User principal =
                new org.springframework.security.core.userdetails.User(
                        "testuser", "encodedPass", Set.of());

        Authentication authentication = new UsernamePasswordAuthenticationToken(principal, null, Set.of());

        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(userRepositoryPort.findByUsername("testuser")).thenReturn(Optional.of(savedUser));
        when(jwtUtil.generateToken(any())).thenReturn("mock-jwt-token");

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("mock-jwt-token", response.getToken());
        assertEquals("testuser", response.getUsername());
    }
}
