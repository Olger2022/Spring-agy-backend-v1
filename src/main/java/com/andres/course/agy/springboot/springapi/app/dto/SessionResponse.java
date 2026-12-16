package com.andres.course.agy.springboot.springapi.app.dto;

public record SessionResponse(
        boolean authenticated,
        UserDto user
) {
}
