package com.challenge.authservice.domain.exception;

public class RoleNotFoundException extends RuntimeException {

    public RoleNotFoundException(String message) {
        super(message);
    }

    public static RoleNotFoundException withName(String name) {
        return new RoleNotFoundException("Role not found: " + name);
    }
}
