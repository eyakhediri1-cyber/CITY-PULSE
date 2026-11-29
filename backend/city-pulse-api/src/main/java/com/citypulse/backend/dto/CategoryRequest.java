package com.citypulse.backend.dto;
import jakarta.validation.constraints.NotBlank;
public record CategoryRequest(@NotBlank String name,String description,String icon) {}
