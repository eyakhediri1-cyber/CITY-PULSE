package com.citypulse.backend.rest;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.citypulse.backend.dto.OpenTripMapPlaceDto;
import com.citypulse.backend.dto.OpenTripMapSearchResponse;
import com.citypulse.backend.service.OpenTripMapService;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@RestController
@RequestMapping("/api/opentripmap")
@CrossOrigin(origins = "${app.cors.allowed-origins:http://localhost:4200}")
@Validated
public class OpenTripMapController {
    private final OpenTripMapService service;

    public OpenTripMapController(OpenTripMapService service) {
        this.service = service;
    }

    @GetMapping("/search")
    public OpenTripMapSearchResponse search(
        @RequestParam String city,
        @RequestParam(required = false) String country,
        @RequestParam(required = false) String categories,
        @RequestParam(defaultValue = "10000") @Min(1000) @Max(50000) int radius,
        @RequestParam(defaultValue = "20") @Min(1) @Max(50) int limit,
        @RequestParam(defaultValue = "0") @Min(0) int offset
    ) {
        return service.search(city, country, categories, radius, limit, offset);
    }

    @GetMapping("/places/{xid}")
    public OpenTripMapPlaceDto details(@PathVariable String xid) {
        return service.details(xid);
    }
}
