package com.citypulse.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ReservationRequest(
    @NotNull @Positive Long activityId,
    @NotNull @Min(1) Integer numberOfPlaces
) {}
