package com.citypulse.backend.dto;

import java.util.List;

public record OpenTripMapSearchResponse(
    String source,
    String city,
    String country,
    Double latitude,
    Double longitude,
    int radius,
    int limit,
    int offset,
    List<OpenTripMapPlaceDto> places,
    String attribution
) {
}
