package com.citypulse.backend.dto;
import java.math.BigDecimal;
 import java.time.LocalDateTime;

 import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
public record ActivityRequest(@NotBlank String title,@NotBlank String description,@NotBlank String location,@NotBlank String address,Double latitude,Double longitude,@NotNull LocalDateTime startDate,@NotNull LocalDateTime endDate,@PositiveOrZero BigDecimal price,@Positive int capacity,@NotNull Long categoryId,String imageUrl) {}
