package com.citypulse.backend.dto;
import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.time.LocalDateTime;
public record ActivityRequest(@NotBlank String title,@NotBlank String description,@NotBlank String location,@NotBlank String address,Double latitude,Double longitude,@NotNull LocalDateTime startDate,@NotNull LocalDateTime endDate,@PositiveOrZero BigDecimal price,@Positive int capacity,@NotNull Long categoryId,String imageUrl) {}
