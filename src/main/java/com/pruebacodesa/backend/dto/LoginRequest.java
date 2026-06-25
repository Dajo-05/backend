package com.pruebacodesa.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
    @NotBlank(message = "el corrrreo es obligatorio")
    @Email(message = " El correo debe ser valido")
    String email,

    @NotBlank(message = "La contraseña es obligatoria")
        String password
) {

}
