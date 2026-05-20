package com.country.routing.exception;

public class CountryNotFoundException extends RuntimeException {

    private static final String ERROR_CODE = "COUNTRY_NOT_FOUND";

    public CountryNotFoundException(String message) {
        super(message);
    }

    public String getErrorCode() {
        return ERROR_CODE;
    }
}
