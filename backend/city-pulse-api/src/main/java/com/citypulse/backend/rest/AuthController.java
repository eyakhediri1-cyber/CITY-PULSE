package com.citypulse.backend.rest;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.citypulse.backend.dto.AuthResponse;
import com.citypulse.backend.dto.LoginRequest;
import com.citypulse.backend.dto.UserDto;
import com.citypulse.backend.entity.User;
import com.citypulse.backend.exception.ResourceNotFoundException;
import com.citypulse.backend.exception.UnauthorizedException;
import com.citypulse.backend.mapper.Mappers;
import com.citypulse.backend.repository.UserRepository;
import com.citypulse.backend.service.JwtService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "${app.cors.allowed-origins:http://localhost:4200}")
public class AuthController {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final Mappers mappers;
    private final JwtService jwtService;

    public AuthController(UserRepository users, PasswordEncoder passwordEncoder,
                          Mappers mappers, JwtService jwtService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.mappers = mappers;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        User user = users.findByEmail(request.email())
            .orElseThrow(() -> new UnauthorizedException("Identifiants invalides"));
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new UnauthorizedException("Identifiants invalides");
        }
        String token = jwtService.generateToken(user);
        return new AuthResponse(token, "Bearer", jwtService.expirationSeconds(), mappers.user(user));
    }

    @GetMapping("/me")
    public UserDto me(Authentication authentication) {
        String email = authentication.getName();
        User user = users.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));
        return mappers.user(user);
    }
}
