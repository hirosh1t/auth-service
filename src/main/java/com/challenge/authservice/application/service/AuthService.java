package com.challenge.authservice.application.service;

import com.challenge.authservice.application.dto.AuthResponse;
import com.challenge.authservice.application.dto.LoginRequest;
import com.challenge.authservice.application.dto.RegisterRequest;
import com.challenge.authservice.application.port.in.AuthUseCase;
import com.challenge.authservice.application.port.out.RoleRepositoryPort;
import com.challenge.authservice.application.port.out.UserRepositoryPort;
import com.challenge.authservice.domain.exception.InvalidCredentialsException;
import com.challenge.authservice.domain.exception.RoleNotFoundException;
import com.challenge.authservice.domain.exception.UserAlreadyExistsException;
import com.challenge.authservice.domain.model.Role;
import com.challenge.authservice.domain.model.RoleName;
import com.challenge.authservice.domain.model.User;
import com.challenge.authservice.infrastructure.security.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthService implements AuthUseCase {

    private final AuthenticationManager authenticationManager;
    private final UserRepositoryPort userRepositoryPort;
    private final RoleRepositoryPort roleRepositoryPort;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(AuthenticationManager authenticationManager,
                       UserRepositoryPort userRepositoryPort,
                       RoleRepositoryPort roleRepositoryPort,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.userRepositoryPort = userRepositoryPort;
        this.roleRepositoryPort = roleRepositoryPort;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String token = jwtUtil.generateToken(userDetails);

            User user = userRepositoryPort.findByUsername(request.getUsername())
                    .orElseThrow(InvalidCredentialsException::new);

            Set<String> roles = user.getRoles().stream()
                    .map(role -> role.getName().name())
                    .collect(Collectors.toSet());

            return new AuthResponse(token, user.getId(), user.getUsername(), user.getEmail(), roles);

        } catch (BadCredentialsException e) {
            throw new InvalidCredentialsException();
        }
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepositoryPort.existsByUsername(request.getUsername())) {
            throw UserAlreadyExistsException.withUsername(request.getUsername());
        }

        if (userRepositoryPort.existsByEmail(request.getEmail())) {
            throw UserAlreadyExistsException.withEmail(request.getEmail());
        }

        Set<Role> roles = resolveRoles(request.getRoles());

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRoles(roles);
        user.setEnabled(true);

        User savedUser = userRepositoryPort.save(user);

        org.springframework.security.core.userdetails.User userDetails =
                new org.springframework.security.core.userdetails.User(
                        savedUser.getUsername(),
                        savedUser.getPassword(),
                        roles.stream()
                                .map(r -> new org.springframework.security.core.authority.SimpleGrantedAuthority(r.getName().name()))
                                .collect(Collectors.toSet())
                );

        String token = jwtUtil.generateToken(userDetails);

        Set<String> roleNames = roles.stream()
                .map(r -> r.getName().name())
                .collect(Collectors.toSet());

        return new AuthResponse(token, savedUser.getId(), savedUser.getUsername(), savedUser.getEmail(), roleNames);
    }

    private Set<Role> resolveRoles(Set<String> requestedRoles) {
        Set<Role> roles = new HashSet<>();

        if (requestedRoles == null || requestedRoles.isEmpty()) {
            Role userRole = roleRepositoryPort.findByName(RoleName.ROLE_USER)
                    .orElseThrow(() -> RoleNotFoundException.withName(RoleName.ROLE_USER.name()));
            roles.add(userRole);
        } else {
            for (String roleName : requestedRoles) {
                RoleName roleEnum = RoleName.valueOf("ROLE_" + roleName.toUpperCase());
                Role role = roleRepositoryPort.findByName(roleEnum)
                        .orElseThrow(() -> RoleNotFoundException.withName(roleEnum.name()));
                roles.add(role);
            }
        }

        return roles;
    }
}
