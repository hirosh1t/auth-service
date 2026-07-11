package com.challenge.authservice.application.port.in;

import com.challenge.authservice.application.dto.UserResponse;

import java.util.List;

public interface UserUseCase {

    List<UserResponse> getAllUsers();

    UserResponse getUserById(Long id);

    UserResponse getUserByUsername(String username);

    void deleteUser(Long id);
}
