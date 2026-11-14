package com.andres.course.agy.springboot.springapi.app.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record UserDto(
        Long id,
        @NotBlank @Size(min = 2, max = 50) String name,
        @NotBlank @Email String email,
        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
        @Size(min = 6, max = 100)
        String password,
        Set<String> roles
) {
}
