package com.challenge.authservice.infrastructure.adapter.out.persistence.mapper;

import com.challenge.authservice.domain.model.Role;
import com.challenge.authservice.domain.model.User;
import com.challenge.authservice.infrastructure.adapter.out.persistence.entity.RoleEntity;
import com.challenge.authservice.infrastructure.adapter.out.persistence.entity.UserEntity;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class UserPersistenceMapper {

    public User toDomain(UserEntity entity) {
        User user = new User();
        user.setId(entity.getId());
        user.setUsername(entity.getUsername());
        user.setEmail(entity.getEmail());
        user.setPassword(entity.getPassword());
        user.setEnabled(entity.isEnabled());
        user.setRoles(entity.getRoles().stream()
                .map(this::roleToDomain)
                .collect(Collectors.toSet()));
        return user;
    }

    public UserEntity toEntity(User domain) {
        UserEntity entity = new UserEntity();
        entity.setId(domain.getId());
        entity.setUsername(domain.getUsername());
        entity.setEmail(domain.getEmail());
        entity.setPassword(domain.getPassword());
        entity.setEnabled(domain.isEnabled());
        entity.setRoles(domain.getRoles().stream()
                .map(this::roleToEntity)
                .collect(Collectors.toSet()));
        return entity;
    }

    private Role roleToDomain(RoleEntity entity) {
        return new Role(entity.getId(), entity.getName());
    }

    private RoleEntity roleToEntity(Role domain) {
        RoleEntity entity = new RoleEntity();
        entity.setId(domain.getId());
        entity.setName(domain.getName());
        return entity;
    }
}
