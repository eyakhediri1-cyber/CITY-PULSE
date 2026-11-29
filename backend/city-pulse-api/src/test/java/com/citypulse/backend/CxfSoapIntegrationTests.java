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

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "jwt.secret=0123456789abcdef0123456789abcdef",
    "jwt.expiration-ms=3600000"
})
@ActiveProfiles("test")
class CxfSoapIntegrationTests {
    @LocalServerPort
    private int port;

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
}
