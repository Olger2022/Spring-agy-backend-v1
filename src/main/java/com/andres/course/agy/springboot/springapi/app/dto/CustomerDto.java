package com.andres.course.agy.springboot.springapi.app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CustomerDto(
        Long id,
        @NotBlank @Size(min = 2, max = 50) String name,
        @NotBlank @Size(min = 2, max = 50) String lastname,
        @NotBlank @Email String email,
        @Size(max = 20) String phone,
        @Size(max = 255) String description
) {
    public CustomerDto(Long id, String name, String lastname, String email, String phone) {
        this(id, name, lastname, email, phone, null);
    }
}
