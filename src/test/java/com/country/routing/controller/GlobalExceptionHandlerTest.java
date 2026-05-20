package com.country.routing.controller;

import com.country.routing.dto.ErrorResponse;
import com.country.routing.exception.CountryNotFoundException;
import com.country.routing.exception.NoRouteFoundException;
import com.country.routing.exception.RoutingServiceException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler();

    @Test
    void handleNoRoute_ReturnsBadRequest() {
        NoRouteFoundException ex = new NoRouteFoundException("CZE", "JPN");

        var response = exceptionHandler.handleNoRoute(ex);

        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getError()).contains("No land route found");
        assertThat(response.getBody().getCode()).isEqualTo("NO_ROUTE_FOUND");
    }

    @Test
    void handleIllegal_ReturnsBadRequest() {
        IllegalArgumentException ex = new IllegalArgumentException("Invalid input");

        var response = exceptionHandler.handleIllegal(ex);

        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo("INVALID_REQUEST");
    }

    @Test
    void handleCountryNotFound_ReturnsBadRequest() {
        CountryNotFoundException ex = new CountryNotFoundException("XXX");

        var response = exceptionHandler.handleCountryNotFound(ex);

        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo("COUNTRY_NOT_FOUND");
    }

    @Test
    void handleRoutingServiceError_ReturnsInternalServerError() {
        RoutingServiceException ex = new RoutingServiceException("Data load failed", "DATA_LOAD_ERROR");

        var response = exceptionHandler.handleRoutingServiceError(ex);

        assertThat(response.getStatusCode().value()).isEqualTo(500);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getError()).contains("Data load failed");
        assertThat(response.getBody().getCode()).isEqualTo("DATA_LOAD_ERROR");
    }

    @Test
    void handleRoutingServiceError_WithCause_ReturnsInternalServerError() {
        Throwable cause = new RuntimeException("Network error");
        RoutingServiceException ex = new RoutingServiceException("Failed to connect", "CONNECTION_ERROR", cause);

        var response = exceptionHandler.handleRoutingServiceError(ex);

        assertThat(response.getStatusCode().value()).isEqualTo(500);
        assertThat(response.getBody().getCode()).isEqualTo("CONNECTION_ERROR");
    }
}
