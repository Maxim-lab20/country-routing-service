package com.country.routing.controller;

import com.country.routing.dto.ErrorResponse;
import com.country.routing.exception.CountryNotFoundException;
import com.country.routing.exception.NoRouteFoundException;
import com.country.routing.exception.RoutingServiceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NoRouteFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoRoute(NoRouteFoundException ex) {
        return ResponseEntity.badRequest().body(new ErrorResponse(ex.getMessage(), "NO_ROUTE_FOUND"));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegal(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(new ErrorResponse(ex.getMessage(), "INVALID_REQUEST"));
    }

    @ExceptionHandler(CountryNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleCountryNotFound(CountryNotFoundException ex) {
        return ResponseEntity.badRequest().body(new ErrorResponse(ex.getMessage(), "COUNTRY_NOT_FOUND"));
    }

    @ExceptionHandler(RoutingServiceException.class)
    public ResponseEntity<ErrorResponse> handleRoutingServiceError(RoutingServiceException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(ex.getMessage(), ex.getCode()));
    }
}
