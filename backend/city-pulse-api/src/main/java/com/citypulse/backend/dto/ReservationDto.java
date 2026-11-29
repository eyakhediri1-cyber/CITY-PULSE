package com.citypulse.backend.dto;
import java.math.BigDecimal;
 import java.time.LocalDateTime;
public record ReservationDto(Long id,String reservationReference,Long userId,Long activityId,String activityTitle,int numberOfPlaces,BigDecimal totalPrice,String status,LocalDateTime reservationDate) {}
