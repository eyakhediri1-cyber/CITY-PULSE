package com.citypulse.backend.dto;

public record OpenTripMapPlaceDto(
    String source,
    String xid,
    String name,
    Double latitude,
    Double longitude,
    String category,
    Double distanceMeters,
    String description,
    String address,
    String imageUrl,
    String wikipediaUrl,
    String websiteUrl,
    boolean reservable
) {
}
