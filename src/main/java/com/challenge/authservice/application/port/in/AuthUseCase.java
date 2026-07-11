package com.challenge.authservice.application.port.in;

import com.challenge.authservice.application.dto.AuthResponse;
import com.challenge.authservice.application.dto.LoginRequest;
import com.challenge.authservice.application.dto.RegisterRequest;

public interface AuthUseCase {

    AuthResponse login(LoginRequest request);

    AuthResponse register(RegisterRequest request);
}
