package com.pruebacodesa.backend.service;

import com.pruebacodesa.backend.dto.*;
import com.pruebacodesa.backend.entity.AppUser;
import com.pruebacodesa.backend.exception.*;
import com.pruebacodesa.backend.repository.AppUserRepository;
import com.pruebacodesa.backend.security.JwtService;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse login(LoginRequest request) {
        AppUser user = appUserRepository.findByEmail(request.email())
                .orElseThrow(() -> new UnauthorizedException("Credenciales inválidas"));

        boolean passwordValida = passwordEncoder.matches(
                request.password(),
                user.getPassword()
        );

        if (!passwordValida) {
            throw new UnauthorizedException("Credenciales inválidas");
        }

        String token = jwtService.generateToken(user);

        return new AuthResponse(
                token,
                "Bearer",
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );
    }

    public ProfileResponse profile(String email) {
        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Usuario no encontrado"));

        return new ProfileResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );
    }
}