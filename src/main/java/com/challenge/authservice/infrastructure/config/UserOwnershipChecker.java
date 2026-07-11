package com.challenge.authservice.infrastructure.config;

import com.challenge.authservice.application.port.out.UserRepositoryPort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component("userOwnershipChecker")
public class UserOwnershipChecker {

    private final UserRepositoryPort userRepositoryPort;

    public UserOwnershipChecker(UserRepositoryPort userRepositoryPort) {
        this.userRepositoryPort = userRepositoryPort;
    }

    public boolean isOwner(Authentication authentication, Long userId) {
        if (authentication == null || !(authentication.getPrincipal() instanceof UserDetails userDetails)) {
            return false;
        }
        return userRepositoryPort.findById(userId)
                .map(user -> user.getUsername().equals(userDetails.getUsername()))
                .orElse(false);
    }
}
