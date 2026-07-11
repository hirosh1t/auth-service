package com.challenge.authservice.infrastructure.config;

import com.challenge.authservice.application.port.out.RoleRepositoryPort;
import com.challenge.authservice.domain.model.Role;
import com.challenge.authservice.domain.model.RoleName;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initRoles(RoleRepositoryPort roleRepositoryPort) {
        return args -> {
            for (RoleName roleName : RoleName.values()) {
                if (roleRepositoryPort.findByName(roleName).isEmpty()) {
                    roleRepositoryPort.save(new Role(null, roleName));
                }
            }
        };
    }
}
