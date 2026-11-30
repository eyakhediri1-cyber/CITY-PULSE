package com.citypulse.backend;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.citypulse.backend.config.OpenTripMapProperties;
import com.citypulse.backend.exception.OpenTripMapException;
import com.citypulse.backend.service.OpenTripMapService;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class OpenTripMapServiceTests {

    private OpenTripMapService service;
    private MockRestServiceServer server;

    @BeforeEach
    void setUp() {
        String baseUrl = "https://api.geoapify.com";

        OpenTripMapProperties properties = new OpenTripMapProperties(
            "test-api-key",
            baseUrl,
            8000,
            50000,
            50,
            30,
            900
        );

        RestClient.Builder builder = RestClient.builder()
            .baseUrl(baseUrl);

        server = MockRestServiceServer.bindTo(builder).build();

        service = new OpenTripMapService(builder.build(), properties);
    }

    @Test
    void searchesAWorldCityAndReturnsExternalPlaces() {

        server.expect(requestTo(org.hamcrest.Matchers.containsString(
            "/v1/geocode/search"
        )))
        .andRespond(withSuccess("""
            {
              "results": [
                {
                  "name": "Paris",
                  "lat": 48.8566,
                  "lon": 2.3522
                }
              ]
            }
            """, MediaType.APPLICATION_JSON));

        server.expect(requestTo(org.hamcrest.Matchers.containsString(
            "/v2/places"
        )))
        .andRespond(withSuccess("""
            {
              "features": [
                {
                  "type": "Feature",
                  "properties": {
                    "place_id": "Q1",
                    "name": "Louvre",
                    "categories": [
                      "entertainment.museum"
                    ],
                    "formatted": "Rue de Rivoli, Paris, France",
                    "distance": 750
                  },
                  "geometry": {
                    "type": "Point",
                    "coordinates": [2.3376, 48.8606]
                  }
                }
              ]
            }
            """, MediaType.APPLICATION_JSON));

        var result = service.search(
            "Paris", "France", "museums", 10000, 20, 0
        );

        assertThat(result.source()).isEqualTo("GEOAPIFY");
        assertThat(result.city()).isEqualTo("Paris");
        assertThat(result.latitude()).isEqualTo(48.8566);
        assertThat(result.longitude()).isEqualTo(2.3522);
        assertThat(result.places()).hasSize(1);

        var place = result.places().getFirst();

        assertThat(place.source()).isEqualTo("GEOAPIFY");
        assertThat(place.xid()).isEqualTo("Q1");
        assertThat(place.name()).isEqualTo("Louvre");
        assertThat(place.latitude()).isEqualTo(48.8606);
        assertThat(place.longitude()).isEqualTo(2.3376);
        assertThat(place.reservable()).isFalse();

        server.verify();
    }

    @Test
    void returnsNotFoundForUnknownCity() {

        server.expect(requestTo(org.hamcrest.Matchers.containsString(
            "/v1/geocode/search"
        )))
        .andRespond(withSuccess("""
            {
              "results": []
            }
            """, MediaType.APPLICATION_JSON));

        assertThatThrownBy(() ->
            service.search("UnknownCity", "", "", 10000, 20, 0)
        )
        .isInstanceOf(OpenTripMapException.class)
        .hasMessage("Ville introuvable");

        server.verify();
    }

    @Test
    void returnsPlaceDetailsWithoutOptionalFields() {

        server.expect(requestTo(org.hamcrest.Matchers.containsString(
            "/v2/place-details"
        )))
        .andRespond(withSuccess("""
            {
              "features": [
                {
                  "type": "Feature",
                  "properties": {
                    "feature_type": "details",
                    "place_id": "Q1",
                    "name": "Louvre"
                  }
                }
              ]
            }
            """, MediaType.APPLICATION_JSON));

        var place = service.details("Q1");

        assertThat(place.source()).isEqualTo("GEOAPIFY");
        assertThat(place.xid()).isEqualTo("Q1");
        assertThat(place.name()).isEqualTo("Louvre");
        assertThat(place.imageUrl()).isNull();
        assertThat(place.description()).isNull();
        assertThat(place.websiteUrl()).isNull();
        assertThat(place.reservable()).isFalse();

        server.verify();
    }

    @Test
    void mapsQuotaExceededResponse() {

        server.expect(requestTo(org.hamcrest.Matchers.containsString(
            "/v1/geocode/search"
        )))
        .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS)
            .body("quota", StandardCharsets.UTF_8)
            .contentType(MediaType.TEXT_PLAIN));

        assertThatThrownBy(() ->
            service.search("Paris", "", "", 10000, 20, 0)
        )
        .isInstanceOf(OpenTripMapException.class)
        .satisfies(error ->
            assertThat(((OpenTripMapException) error).getStatus())
                .isEqualTo(429)
        );

        server.verify();
    }

    @Test
    void rejectsMissingApiKey() {

        OpenTripMapProperties missing = new OpenTripMapProperties(
            "",
            "https://api.geoapify.com",
            8000,
            50000,
            50,
            30,
            900
        );

        OpenTripMapService noKeyService = new OpenTripMapService(
            RestClient.builder(),
            missing
        );

        assertThatThrownBy(() ->
            noKeyService.search("Paris", "France", "", 10000, 20, 0)
        )
        .isInstanceOf(OpenTripMapException.class)
        .satisfies(error ->
            assertThat(((OpenTripMapException) error).getStatus())
                .isEqualTo(503)
        );
    }
}
