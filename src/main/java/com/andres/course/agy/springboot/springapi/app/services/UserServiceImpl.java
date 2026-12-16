package com.andres.course.agy.springboot.springapi.app.services;

import com.andres.course.agy.springboot.springapi.app.dto.UserDto;
import com.andres.course.agy.springboot.springapi.app.exceptions.EmailAlreadyExistsException;
import com.andres.course.agy.springboot.springapi.app.mappers.UserMapper;
import com.andres.course.agy.springboot.springapi.app.models.User;
import com.andres.course.agy.springboot.springapi.app.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDto> findAll() {
        return userRepository.findAll()
                .stream()
                .map(userMapper::entityToDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserDto> findById(Long id) {
        return userRepository.findById(id)
                .map(userMapper::entityToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserDto> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        return userRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .map(userMapper::entityToDto);
    }

    @Override
    @Transactional
    public UserDto save(UserDto userDto) {
        String normalizedEmail = userDto.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.findByEmail(normalizedEmail).isPresent()) {
            throw new EmailAlreadyExistsException("El email '" + normalizedEmail + "' ya está en uso");
        }
        if (userDto.password() == null || userDto.password().isBlank()) {
            throw new IllegalArgumentException("La contraseña es obligatoria para crear un usuario");
        }

        User user = userMapper.dtoToEntity(userDto);
        user.setId(null);
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(userDto.password()));

        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            user.setRoles(new HashSet<>(Set.of("ROLE_USER")));
        }

        User savedUser = userRepository.save(user);
        return userMapper.entityToDto(savedUser);
    }

    @Override
    @Transactional
    public Optional<UserDto> update(Long id, UserDto userDto) {
        String normalizedEmail = userDto.email().trim().toLowerCase(Locale.ROOT);
        return userRepository.findById(id).map(userDb -> {
            userRepository.findByEmail(normalizedEmail)
                    .filter(existing -> !existing.getId().equals(id))
                    .ifPresent(existing -> {
                        throw new EmailAlreadyExistsException("El email '" + normalizedEmail + "' ya está en uso");
                    });

            userDb.setName(userDto.name());
            userDb.setEmail(normalizedEmail);

            if (userDto.password() != null && !userDto.password().isBlank()) {
                userDb.setPassword(passwordEncoder.encode(userDto.password()));
            }

            if (userDto.roles() != null && !userDto.roles().isEmpty()) {
                userDb.setRoles(new HashSet<>(userDto.roles()));
            }

            User updatedUser = userRepository.save(userDb);
            return userMapper.entityToDto(updatedUser);
        });
    }

    @Override
    @Transactional
    public Optional<UserDto> delete(Long id) {
        return userRepository.findById(id).map(userDb -> {
            userRepository.delete(userDb);
            return userMapper.entityToDto(userDb);
        });
    }
}
