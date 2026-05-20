package com.country.routing.exception;

public class RoutingServiceException extends RuntimeException {

    private final String code;

    public RoutingServiceException(String message, String code) {
        super(message);
        this.code = code;
    }

    public RoutingServiceException(String message, String code, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
