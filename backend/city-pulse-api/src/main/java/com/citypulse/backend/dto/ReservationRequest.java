package com.citypulse.backend.dto;
import jakarta.validation.constraints.*;
public record ReservationRequest(@NotNull @Positive Long userId,@NotNull @Positive Long activityId,@NotNull @Min(1) Integer numberOfPlaces) {}
