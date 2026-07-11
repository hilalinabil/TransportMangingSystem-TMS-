package com.example.tms.authService.config;

import com.example.tms.authService.entity.StaffUser;
import com.example.tms.authService.entity.enums.Role;
import com.example.tms.authService.repository.StaffUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class SuperAdminSeeder implements CommandLineRunner {

    private final StaffUserRepository staffUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${SUPER-EMAIL}")
    private String email;

    @Value("${SUPER-PASSWRD}")
    private String password;

    @Value("${SUPER-MATR}")
    private String matr;

    @Override
    public void run(String... args) {
        if (staffUserRepository.countByRole(Role.SUPER_ADMIN) == 0) {
            log.info("No SUPER_ADMIN found in database. Initializing default Super Admin...");

            StaffUser superAdmin = StaffUser.builder()
                    .matricule(matr)
                    .firstName("Super")
                    .lastName("Admin")
                    .email(email)
                    .password(passwordEncoder.encode(password))
                    .role(Role.SUPER_ADMIN)
                    .createdById(null) // Super Admin has no creator
                    .enabled(true)
                    .build();

            staffUserRepository.save(superAdmin);
            log.info("SUPER_ADMIN initialized successfully. Username/Matricule , Email: {}", email);
        } else {
            log.info("SUPER_ADMIN already exists. Skipping initialization.");
        }
    }
}
