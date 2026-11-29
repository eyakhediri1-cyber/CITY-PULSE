package com.citypulse.backend.dto;
import java.math.BigDecimal;
 import java.time.LocalDateTime;
public record ActivityDto(Long id,String title,String description,String location,String address,Double latitude,Double longitude,LocalDateTime startDate,LocalDateTime endDate,BigDecimal price,int capacity,int availablePlaces,String imageUrl,CategoryDto category,LocalDateTime createdAt) {}
