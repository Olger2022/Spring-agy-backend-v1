package com.andres.course.agy.springboot.springapi.app.mappers;

import com.andres.course.agy.springboot.springapi.app.dto.UserDto;
import com.andres.course.agy.springboot.springapi.app.models.User;
import org.springframework.stereotype.Component;

import java.util.HashSet;

@Component
public class UserMapper {

    public UserDto entityToDto(User user) {
        if (user == null) {
            return null;
        }
        return new UserDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                null,
                user.getRoles() != null ? new HashSet<>(user.getRoles()) : new HashSet<>()
        );
    }

    public User dtoToEntity(UserDto dto) {
        if (dto == null) {
            return null;
        }
        User user = new User();
        user.setId(dto.id());
        user.setName(dto.name());
        user.setEmail(dto.email());
        user.setPassword(dto.password());
        user.setRoles(dto.roles() != null ? new HashSet<>(dto.roles()) : new HashSet<>());
        return user;
    }
}
