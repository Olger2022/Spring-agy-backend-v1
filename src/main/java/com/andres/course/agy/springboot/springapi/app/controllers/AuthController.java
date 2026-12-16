package com.andres.course.agy.springboot.springapi.app.controllers;

import com.andres.course.agy.springboot.springapi.app.dto.AuthResponse;
import com.andres.course.agy.springboot.springapi.app.dto.LoginRequest;
import com.andres.course.agy.springboot.springapi.app.dto.RegisterRequest;
import com.andres.course.agy.springboot.springapi.app.dto.SessionResponse;
import com.andres.course.agy.springboot.springapi.app.dto.UserDto;
import com.andres.course.agy.springboot.springapi.app.exceptions.UserNotFoundException;
import com.andres.course.agy.springboot.springapi.app.security.JwtCookieUtil;
import com.andres.course.agy.springboot.springapi.app.security.JwtService;
import com.andres.course.agy.springboot.springapi.app.services.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final JwtCookieUtil jwtCookieUtil;
    private final UserService userService;
    private final UserDetailsService userDetailsService;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtService jwtService,
                          JwtCookieUtil jwtCookieUtil,
                          UserService userService,
                          UserDetailsService userDetailsService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.jwtCookieUtil = jwtCookieUtil;
        this.userService = userService;
        this.userDetailsService = userDetailsService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        String normalizedEmail = loginRequest.email().trim().toLowerCase(Locale.ROOT);
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, loginRequest.password())
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String jwtToken = jwtService.generateToken(userDetails);
        ResponseCookie cookie = jwtCookieUtil.createJwtCookie(jwtToken);

        UserDto userDto = userService.findByEmail(normalizedEmail)
                .orElse(new UserDto(null, userDetails.getUsername(), userDetails.getUsername(), null, null));

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(new AuthResponse("Inicio de sesión exitoso", userDto));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest registerRequest) {
        UserDto newUser = new UserDto(
                null,
                registerRequest.name().trim(),
                registerRequest.email().trim().toLowerCase(Locale.ROOT),
                registerRequest.password(),
                Set.of("ROLE_USER")
        );

        UserDto createdUser = userService.save(newUser);
        UserDetails userDetails = userDetailsService.loadUserByUsername(createdUser.email());
        String jwtToken = jwtService.generateToken(userDetails);
        ResponseCookie cookie = jwtCookieUtil.createJwtCookie(jwtToken);

        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(new AuthResponse("Cuenta creada exitosamente", createdUser));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        ResponseCookie cleanCookie = jwtCookieUtil.createCleanJwtCookie();
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cleanCookie.toString())
                .body(Map.of("message", "Sesión cerrada correctamente"));
    }

    @GetMapping("/session")
    public ResponseEntity<SessionResponse> getSessionStatus() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            return ResponseEntity.ok(new SessionResponse(false, null));
        }

        String email = authentication.getName();
        return userService.findByEmail(email)
                .map(user -> ResponseEntity.ok(new SessionResponse(true, user)))
                .orElseGet(() -> ResponseEntity.ok(new SessionResponse(false, null)));
    }

    @GetMapping("/me")
    public ResponseEntity<UserDto> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String email = authentication.getName();
        return userService.findByEmail(email)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado: " + email));
    }
}
