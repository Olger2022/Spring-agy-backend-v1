package com.andres.course.agy.springboot.springapi.app.dto;

public record AuthResponse(
        String message,
        UserDto user
) {
}
