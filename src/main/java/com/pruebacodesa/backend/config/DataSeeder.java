package com.pruebacodesa.backend.config;

import com.pruebacodesa.backend.entity.AppUser;
import com.pruebacodesa.backend.enums.*;
import com.pruebacodesa.backend.repository.AppUserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class DataSeeder implements CommandLineRunner {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        createUserIfNotExists(
                "Administrador",
                "admin@codesa.com",
                "Admin123*",
                Role.ADMIN
        );

        createUserIfNotExists(
                "Usuario Demo",
                "user@codesa.com",
                "User123*",
                Role.USER
        );

        createUserIfNotExists(
                "Otro Usuario",
                "other@codesa.com",
                "Other123*",
                Role.USER
        );
    }

    private void createUserIfNotExists(String name, String email, String password, Role role) {
        if (appUserRepository.existsByEmail(email)) {
            return;
        }

        AppUser user = AppUser.builder()
                .name(name)
                .email(email)
                .password(passwordEncoder.encode(password))
                .role(role)
                .build();

        appUserRepository.save(user);
    }
}
