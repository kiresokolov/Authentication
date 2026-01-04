package com.example.authentication.config;

import com.example.authentication.model.Role;
import com.example.authentication.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedRoles(RoleRepository roleRepository) {
        return args -> {

            if (roleRepository.findByName("ORG_ADMIN") == null) {
                Role admin = new Role();
                admin.setName("ORG_ADMIN");
                roleRepository.save(admin);
            }

            if (roleRepository.findByName("ORG_USER") == null) {
                Role user = new Role();
                user.setName("ORG_USER");
                roleRepository.save(user);
            }
        };
    }
}