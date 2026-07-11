package com.challenge.authservice.application.service;

import com.challenge.authservice.application.dto.UserResponse;
import com.challenge.authservice.application.port.in.UserUseCase;
import com.challenge.authservice.application.port.out.UserRepositoryPort;
import com.challenge.authservice.domain.exception.UserNotFoundException;
import com.challenge.authservice.domain.model.User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService implements UserUseCase {

    private final UserRepositoryPort userRepositoryPort;

    public UserService(UserRepositoryPort userRepositoryPort) {
        this.userRepositoryPort = userRepositoryPort;
    }

    @Override
    public List<UserResponse> getAllUsers() {
        return userRepositoryPort.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public UserResponse getUserById(Long id) {
        User user = userRepositoryPort.findById(id)
                .orElseThrow(() -> UserNotFoundException.withId(id));
        return toResponse(user);
    }

    @Override
    public UserResponse getUserByUsername(String username) {
        User user = userRepositoryPort.findByUsername(username)
                .orElseThrow(() -> UserNotFoundException.withUsername(username));
        return toResponse(user);
    }

    @Override
    public void deleteUser(Long id) {
        if (!userRepositoryPort.findById(id).isPresent()) {
            throw UserNotFoundException.withId(id);
        }
        userRepositoryPort.deleteById(id);
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRoles().stream()
                        .map(r -> r.getName().name())
                        .collect(Collectors.toSet()),
                user.isEnabled()
        );
    }
}
