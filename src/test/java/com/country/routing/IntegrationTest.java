package com.country.routing;

import com.country.routing.config.TestCountryDataConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestCountryDataConfig.class)
@ActiveProfiles("test")
class IntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String baseUrl() {
        return "http://localhost:" + port + "/routing";
    }

    @Test
    void getRoute_ValidRoute_ReturnsRouteSuccessfully() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                baseUrl() + "/CZE/ITA",
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("route")).isNotNull();

        @SuppressWarnings("unchecked")
        List<String> route = (List<String>) response.getBody().get("route");
        assertThat(route).isNotEmpty();
        assertThat(route.get(0)).isEqualTo("CZE");
        assertThat(route.get(route.size() - 1)).isEqualTo("ITA");
        assertThat(route).contains("AUT");
    }

    @Test
    void getRoute_NoRouteExists_ReturnsBadRequest() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                baseUrl() + "/JPN/CZE",
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("error")).isNotNull();
        assertThat(response.getBody().get("code")).isEqualTo("NO_ROUTE_FOUND");
    }

    @Test
    void getRoute_SameOriginAndDestination_ReturnsBadRequest() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                baseUrl() + "/CZE/CZE",
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("error")).isNotNull();
        assertThat(response.getBody().get("code")).isEqualTo("INVALID_REQUEST");
    }

    @Test
    void getRoute_InvalidCountryCode_ReturnsBadRequest() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                baseUrl() + "/XXX/YYY",
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("error")).isNotNull();
        assertThat(response.getBody().get("code")).isEqualTo("COUNTRY_NOT_FOUND");
    }
}
