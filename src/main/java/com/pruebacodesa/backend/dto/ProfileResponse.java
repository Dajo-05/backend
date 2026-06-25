package com.pruebacodesa.backend.dto;

public record ProfileResponse(
        Long id,
        String name,
        String email,
        String role
) {

}
