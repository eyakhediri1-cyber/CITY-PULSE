package com.citypulse.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "geoapify")
public record OpenTripMapProperties(
    String apiKey,
    String baseUrl,
    int timeoutMs,
    int maxRadius,
    int maxLimit,
    int rateLimitPerMinute,
    long cacheTtlSeconds
) {}
