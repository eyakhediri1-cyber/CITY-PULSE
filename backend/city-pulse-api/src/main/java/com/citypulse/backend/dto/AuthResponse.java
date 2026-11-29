package com.citypulse.backend.dto;

public record AuthResponse(String accessToken, String tokenType, long expiresIn, UserDto user) {
}
