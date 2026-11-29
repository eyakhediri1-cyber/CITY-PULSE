package com.citypulse.backend.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.citypulse.backend.dto.UserDto;
import com.citypulse.backend.dto.UserRegistrationRequest;
import com.citypulse.backend.entity.User;
import com.citypulse.backend.exception.BusinessException;
import com.citypulse.backend.exception.ResourceNotFoundException;
import com.citypulse.backend.mapper.Mappers;
import com.citypulse.backend.repository.UserRepository;

@Service
public class UserService {
    private final UserRepository repository;
    private final Mappers mappers;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository repository, Mappers mappers, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.mappers = mappers;
        this.passwordEncoder = passwordEncoder;
    }

    public UserDto register(UserRegistrationRequest request) {
        if (repository.findByEmail(request.email()).isPresent()) {
            throw new BusinessException("Cet email est déjà enregistré");
        }
        User user = new User();
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(User.Role.USER);
        return mappers.user(repository.save(user));
    }

    public UserDto findById(Long id) {
        return mappers.user(repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable")));
    }

    public UserDto findByEmail(String email) {
        return mappers.user(repository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable")));
    }
}
