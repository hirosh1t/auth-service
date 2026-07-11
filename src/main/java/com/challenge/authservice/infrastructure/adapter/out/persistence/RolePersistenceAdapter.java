package com.challenge.authservice.infrastructure.adapter.out.persistence;

import com.challenge.authservice.application.port.out.RoleRepositoryPort;
import com.challenge.authservice.domain.model.Role;
import com.challenge.authservice.domain.model.RoleName;
import com.challenge.authservice.infrastructure.adapter.out.persistence.entity.RoleEntity;
import com.challenge.authservice.infrastructure.adapter.out.persistence.repository.RoleJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class RolePersistenceAdapter implements RoleRepositoryPort {

    private final RoleJpaRepository roleJpaRepository;

    public RolePersistenceAdapter(RoleJpaRepository roleJpaRepository) {
        this.roleJpaRepository = roleJpaRepository;
    }

    @Override
    public Optional<Role> findByName(RoleName name) {
        return roleJpaRepository.findByName(name)
                .map(entity -> new Role(entity.getId(), entity.getName()));
    }

    @Override
    public Role save(Role role) {
        RoleEntity entity = new RoleEntity(role.getName());
        entity.setId(role.getId());
        RoleEntity saved = roleJpaRepository.save(entity);
        return new Role(saved.getId(), saved.getName());
    }
}
