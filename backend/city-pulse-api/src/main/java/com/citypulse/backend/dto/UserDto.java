package com.citypulse.backend.dto;
import java.time.LocalDateTime;
public record UserDto(Long id,String firstName,String lastName,String email,String role,LocalDateTime createdAt) {}
