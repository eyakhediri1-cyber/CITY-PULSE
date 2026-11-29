package com.citypulse.backend;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Autowired;
import com.citypulse.backend.entity.Reservation;
import com.citypulse.backend.repository.ActivityRepository;
import com.citypulse.backend.repository.ReservationRepository;
import com.citypulse.backend.repository.UserRepository;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "jwt.secret=0123456789abcdef0123456789abcdef",
    "jwt.expiration-ms=3600000"
})
@ActiveProfiles("test")
class CxfSoapIntegrationTests {
    @LocalServerPort
    private int port;

    @Autowired ReservationRepository reservations;
    @Autowired UserRepository users;
    @Autowired ActivityRepository activities;

    @Test
    void reservationWsdlIsAccessible() {
        String url = "http://localhost:" + port + "/services/reservations?wsdl";
        ResponseEntity<String> response = new RestTemplate().getForEntity(url, String.class);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).contains("ReservationSoapService");
    }

    @Test
    void checkAvailabilitySoapOperationReturnsARealResponse() {
        String url = "http://localhost:" + port + "/services/reservations";
        String envelope = """
            <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                              xmlns:soap="http://soap.backend.citypulse.com/">
              <soapenv:Header/><soapenv:Body>
                <soap:checkAvailability><activityId>1</activityId><numberOfPlaces>2</numberOfPlaces></soap:checkAvailability>
              </soapenv:Body>
            </soapenv:Envelope>
            """;
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_XML);
        ResponseEntity<String> response = new RestTemplate().postForEntity(url, new HttpEntity<>(envelope, headers), String.class);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).contains("checkAvailabilityResponse");
        assertThat(response.getBody()).contains("<available>true</available>");
    }

    @Test
    void validateDetailsAndCancelSoapOperationsWork() {
        String reference = "CP-SOAP-AUDIT-TEST";
        Reservation existing = reservations.findByReservationReference(reference).orElseGet(Reservation::new);
        existing.setReservationReference(reference);
        existing.setUser(users.findByEmail("demo@citypulse.tn").orElseThrow());
        existing.setActivity(activities.findAll().stream().findFirst().orElseThrow());
        existing.setNumberOfPlaces(1);
        existing.setTotalPrice(existing.getActivity().getPrice().multiply(BigDecimal.ONE));
        existing.setStatus(Reservation.Status.CONFIRMED);
        reservations.saveAndFlush(existing);

        String base = "http://localhost:" + port + "/services/reservations";

        String validateEnvelope = """
            <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                              xmlns:soap="http://soap.backend.citypulse.com/"><soapenv:Header/><soapenv:Body>
              <soap:validateReservation><reservationReference>%s</reservationReference></soap:validateReservation>
            </soapenv:Body></soapenv:Envelope>
            """.formatted(reference);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_XML);
        ResponseEntity<String> validate = new RestTemplate().postForEntity(base,
            new HttpEntity<>(validateEnvelope, headers), String.class);
        assertThat(validate.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(validate.getBody()).contains("<return>true</return>");

        String detailsEnvelope = """
            <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                              xmlns:soap="http://soap.backend.citypulse.com/"><soapenv:Header/><soapenv:Body>
              <soap:getReservationDetails><reservationReference>%s</reservationReference></soap:getReservationDetails>
            </soapenv:Body></soapenv:Envelope>
            """.formatted(reference);
        ResponseEntity<String> details = new RestTemplate().postForEntity(base,
            new HttpEntity<>(detailsEnvelope, headers), String.class);
        assertThat(details.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(details.getBody()).contains(reference);

        String cancelEnvelope = """
            <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                              xmlns:soap="http://soap.backend.citypulse.com/"><soapenv:Header/><soapenv:Body>
              <soap:cancelReservation><reservationReference>%s</reservationReference></soap:cancelReservation>
            </soapenv:Body></soapenv:Envelope>
            """.formatted(reference);
        ResponseEntity<String> cancelled = new RestTemplate().postForEntity(base,
            new HttpEntity<>(cancelEnvelope, headers), String.class);
        assertThat(cancelled.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(cancelled.getBody()).contains("<status>CANCELLED</status>");
    }
}
