package com.citypulse.backend.dto;
import jakarta.validation.constraints.*;
public record UserRegistrationRequest(@NotBlank String firstName,@NotBlank String lastName,@Email @NotBlank String email,@Size(min=6,max=100) String password) {}
