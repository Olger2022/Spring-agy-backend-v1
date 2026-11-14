package com.andres.course.agy.springboot.springapi.app.services;

import com.andres.course.agy.springboot.springapi.app.dto.UserDto;

import java.util.List;
import java.util.Optional;

public interface UserService {

    List<UserDto> findAll();

    Optional<UserDto> findById(Long id);

    Optional<UserDto> findByEmail(String email);

    UserDto save(UserDto userDto);

    Optional<UserDto> update(Long id, UserDto userDto);

    Optional<UserDto> delete(Long id);
}
