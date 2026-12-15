package com.andres.course.agy.springboot.springapi.app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "El email no puede estar vacío")
        @Email(message = "El formato de email es inválido")
        String email,

        @NotBlank(message = "La contraseña no puede estar vacía")
        String password
) {
    public LoginRequest {
        if (email != null) {
            email = email.trim();
        }
    }
}
