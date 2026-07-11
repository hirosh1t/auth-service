package com.challenge.authservice.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "roles")
public class RoleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(length = 30, unique = true, nullable = false)
    private com.challenge.authservice.domain.model.RoleName name;

    public RoleEntity() {}

    public RoleEntity(com.challenge.authservice.domain.model.RoleName name) {
        this.name = name;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public com.challenge.authservice.domain.model.RoleName getName() { return name; }
    public void setName(com.challenge.authservice.domain.model.RoleName name) { this.name = name; }
}
