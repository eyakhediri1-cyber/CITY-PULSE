package com.citypulse.backend.service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.citypulse.backend.config.OpenTripMapProperties;
import com.citypulse.backend.dto.OpenTripMapPlaceDto;
import com.citypulse.backend.dto.OpenTripMapSearchResponse;
import com.citypulse.backend.exception.OpenTripMapException;
import com.fasterxml.jackson.databind.JsonNode;

@Service
public class OpenTripMapService {

    private final RestClient client;
    private final OpenTripMapProperties properties;
    private final Map<String, CacheEntry> cache = new ConcurrentHashMap<>();
    private final AtomicInteger requestCount = new AtomicInteger();
    private volatile Instant windowStarted = Instant.now();

    @Autowired
    public OpenTripMapService(RestClient.Builder builder,
                              OpenTripMapProperties properties) {
        var factory = new org.springframework.http.client.SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(properties.timeoutMs());
        factory.setReadTimeout(properties.timeoutMs());

        this.client = builder
            .baseUrl(properties.baseUrl())
            .requestFactory(factory)
            .build();
        this.properties = properties;
    }

    public OpenTripMapService(RestClient client,
                              OpenTripMapProperties properties) {
        this.client = client;
        this.properties = properties;
    }

    public OpenTripMapSearchResponse search(
        String city, String country, String categories,
        int radius, int limit, int offset
    ) {
        validateApiKey();

        if (city == null || city.isBlank()) {
            throw new OpenTripMapException("La ville est requise", 400);
        }

        radius = Math.max(1000,
            Math.min(radius <= 0 ? 10000 : radius, properties.maxRadius()));
        limit = Math.max(1,
            Math.min(limit <= 0 ? 20 : limit, properties.maxLimit()));
        offset = Math.max(0, offset);

        String countryValue = country == null ? "" : country.trim();
        String cacheKey = "search:" + city.toLowerCase().trim()
            + ":" + countryValue.toLowerCase()
            + ":" + (categories == null ? "" : categories.toLowerCase())
            + ":" + radius + ":" + limit + ":" + offset;

        CacheEntry cached = cache.get(cacheKey);
        if (cached != null && Instant.now().isBefore(cached.expiresAt())) {
            return (OpenTripMapSearchResponse) cached.value();
        }

        cache.entrySet().removeIf(
            entry -> Instant.now().isAfter(entry.getValue().expiresAt())
        );

        String location = city.trim()
            + (countryValue.isBlank() ? "" : ", " + countryValue);

        JsonNode geocode = externalGet("/v1/geocode/search", Map.of(
            "text", location,
            "format", "json",
            "limit", 1,
            "lang", "fr"
        ));

        JsonNode results = geocode == null ? null : geocode.path("results");

        if (results == null || !results.isArray() || results.isEmpty()) {
            throw new OpenTripMapException("Ville introuvable", 404);
        }

        JsonNode locationData = results.get(0);
        double latitude = locationData.path("lat").asDouble();
        double longitude = locationData.path("lon").asDouble();

        if (locationData.path("lat").isMissingNode()
            || locationData.path("lon").isMissingNode()) {
            throw new OpenTripMapException(
                "Coordonnées de la ville introuvables", 404
            );
        }

        String geoCategories = mapCategories(categories);

        Map<String, Object> params = new java.util.LinkedHashMap<>();
        params.put("categories", geoCategories);
        params.put("filter",
            "circle:" + longitude + "," + latitude + "," + radius);
        params.put("bias", "proximity:" + longitude + "," + latitude);
        params.put("limit", limit);
        params.put("offset", offset);
        params.put("lang", "fr");

        JsonNode placesResult = externalGet("/v2/places", params);
        JsonNode features = placesResult == null
            ? null : placesResult.path("features");

        List<OpenTripMapPlaceDto> places = new ArrayList<>();

        if (features != null && features.isArray()) {
            for (JsonNode feature : features) {
                JsonNode p = feature.path("properties");
                JsonNode coordinates = feature.path("geometry").path("coordinates");

                String placeId = text(p, "place_id");
                if (placeId.isBlank()) continue;

                Double lon = coordinates.isArray() && coordinates.size() >= 2
                    ? coordinates.get(0).asDouble() : nullableDouble(p, "lon");

                Double lat = coordinates.isArray() && coordinates.size() >= 2
                    ? coordinates.get(1).asDouble() : nullableDouble(p, "lat");

                String name = text(p, "name");
                String category = categoriesText(p.path("categories"));

                places.add(new OpenTripMapPlaceDto(
                    "GEOAPIFY",
                    placeId,
                    name.isBlank() ? "Lieu sans nom" : name,
                    lat,
                    lon,
                    category,
                    nullableDouble(p, "distance"),
                    null,
                    address(p),
                    null,
                    null,
                    nullableText(p, "website"),
                    false
                ));
            }
        }

        OpenTripMapSearchResponse response =
            new OpenTripMapSearchResponse(
                "GEOAPIFY",
                city.trim(),
                countryValue,
                latitude,
                longitude,
                radius,
                limit,
                offset,
                places,
                "Données © OpenStreetMap contributors · Geoapify"
            );

        cache.put(cacheKey, new CacheEntry(
            response,
            Instant.now().plusSeconds(properties.cacheTtlSeconds())
        ));

        return response;
    }

    public OpenTripMapPlaceDto details(String xid) {
        validateApiKey();

        if (xid == null || xid.isBlank()) {
            throw new OpenTripMapException(
                "Identifiant du lieu requis", 400
            );
        }

        String cacheKey = "details:" + xid;
        CacheEntry cached = cache.get(cacheKey);

        if (cached != null && Instant.now().isBefore(cached.expiresAt())) {
            return (OpenTripMapPlaceDto) cached.value();
        }

        JsonNode response = externalGet("/v2/place-details",
            Map.of("id", xid, "features", "details", "lang", "fr"));

        JsonNode features = response == null
            ? null : response.path("features");

        JsonNode detail = null;

        if (features != null && features.isArray()) {
            for (JsonNode feature : features) {
                if ("details".equals(
                    text(feature.path("properties"), "feature_type"))) {
                    detail = feature.path("properties");
                    break;
                }
            }
        }

        if (detail == null || detail.isMissingNode() || detail.isNull()) {
            throw new OpenTripMapException("Lieu introuvable", 404);
        }

        String wikipediaUrl = null;
        JsonNode wiki = detail.path("wiki_and_media");

        if (wiki.hasNonNull("wikipedia")) {
            JsonNode wikipedia = wiki.path("wikipedia");
            wikipediaUrl = wikipedia.isTextual()
                ? wikipedia.asText()
                : text(wikipedia, "url");
        }

        String website = nullableText(detail, "website");
        String description = nullableText(detail, "description");

        OpenTripMapPlaceDto place = new OpenTripMapPlaceDto(
            "GEOAPIFY",
            text(detail, "place_id").isBlank()
                ? xid : text(detail, "place_id"),
            text(detail, "name"),
            nullableDouble(detail, "lat"),
            nullableDouble(detail, "lon"),
            categoriesText(detail.path("categories")),
            null,
            description,
            address(detail),
            null,
            wikipediaUrl,
            website,
            false
        );

        cache.put(cacheKey, new CacheEntry(
            place,
            Instant.now().plusSeconds(properties.cacheTtlSeconds())
        ));

        return place;
    }

    private String mapCategories(String category) {
        if (category == null || category.isBlank()) {
            return "tourism,entertainment,heritage,leisure,natural";
        }

        return switch (category.trim().toLowerCase()) {
            case "interesting_places" ->
                "tourism,entertainment,heritage,leisure,natural";
            case "museums" -> "entertainment.museum";
            case "historic" -> "heritage";
            case "natural" -> "natural";
            case "parks" -> "leisure.park";
            case "religion" -> "religion";
            default -> category.trim();
        };
    }

    private JsonNode externalGet(String path, Map<String, Object> parameters) {
        checkRateLimit();

        try {
            return client.get()
                .uri(uriBuilder -> {
                    uriBuilder.path(path);
                    parameters.forEach(uriBuilder::queryParam);
                    uriBuilder.queryParam("apiKey", properties.apiKey());
                    return uriBuilder.build();
                })
                .retrieve()
                .body(JsonNode.class);

        } catch (HttpClientErrorException e) {
            int status = e.getStatusCode().value();

            if (status == 429) {
                throw new OpenTripMapException(
                    "Quota Geoapify dépassé. Réessayez plus tard.", 429
                );
            }

            if (status == 401 || status == 403) {
                throw new OpenTripMapException(
                    "Clé Geoapify invalide ou accès refusé", 502
                );
            }

            throw new OpenTripMapException(
                "Requête Geoapify invalide", status
            );

        } catch (HttpServerErrorException e) {
            throw new OpenTripMapException(
                "Geoapify est temporairement indisponible", 503
            );

        } catch (RestClientResponseException e) {
            throw new OpenTripMapException(
                "Erreur de communication avec Geoapify", 502
            );

        } catch (ResourceAccessException e) {
            throw new OpenTripMapException(
                "Geoapify est inaccessible", 503
            );
        }
    }

    private void validateApiKey() {
        if (properties.apiKey() == null || properties.apiKey().isBlank()) {
            throw new OpenTripMapException(
                "Clé Geoapify non configurée", 503
            );
        }
    }

    private synchronized void checkRateLimit() {
        Instant now = Instant.now();

        if (Duration.between(windowStarted, now).toMillis() >= 60_000) {
            windowStarted = now;
            requestCount.set(0);
        }

        if (requestCount.incrementAndGet()
            > properties.rateLimitPerMinute()) {
            throw new OpenTripMapException(
                "Limite locale de requêtes dépassée. Réessayez dans une minute.",
                429
            );
        }
    }

    private String text(JsonNode node, String field) {
        JsonNode value = node.path(field);
        return value.isMissingNode() || value.isNull()
            ? "" : value.asText();
    }

    private String nullableText(JsonNode node, String field) {
        String value = text(node, field);
        return value.isBlank() ? null : value;
    }

    private Double nullableDouble(JsonNode node, String field) {
        JsonNode value = node.path(field);
        return value.isMissingNode() || value.isNull()
            || !value.isNumber() ? null : value.asDouble();
    }

    private String categoriesText(JsonNode categories) {
        if (categories == null || !categories.isArray()) return null;

        List<String> values = new ArrayList<>();
        categories.forEach(value -> values.add(value.asText()));

        return values.isEmpty() ? null : String.join(", ", values);
    }

    private String address(JsonNode p) {
        String formatted = text(p, "formatted");
        if (!formatted.isBlank()) return formatted;

        List<String> values = new ArrayList<>();
        for (String field : List.of(
            "housenumber", "street", "postcode", "city", "state", "country"
        )) {
            String value = text(p, field);
            if (!value.isBlank()) values.add(value);
        }

        return values.isEmpty() ? null : String.join(", ", values);
    }

    private record CacheEntry(Object value, Instant expiresAt) {}
}
