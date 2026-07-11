package com.challenge.authservice.application.port.out;

import com.challenge.authservice.domain.model.Role;
import com.challenge.authservice.domain.model.RoleName;

import java.util.Optional;

public interface RoleRepositoryPort {

    Optional<Role> findByName(RoleName name);

    Role save(Role role);
}
