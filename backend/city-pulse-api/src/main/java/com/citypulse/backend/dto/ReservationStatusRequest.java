package com.citypulse.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record ReservationStatusRequest(@NotBlank String status) {
}
