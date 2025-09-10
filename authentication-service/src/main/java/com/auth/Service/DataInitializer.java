package com.auth.Service;

import com.auth.Entity.Role;
import com.auth.Entity.UserRole;
import com.auth.Repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer {

    @Bean
    CommandLineRunner initRoles(RoleRepository roleRepository) {
        return args -> {
            if (roleRepository.count() == 0) {
                roleRepository.save(new Role(UserRole.ROLE_ADMIN));
                roleRepository.save(new Role(UserRole.ROLE_DOCTOR));
                roleRepository.save(new Role(UserRole.ROLE_PATIENT));
            }
        };
    }

}
