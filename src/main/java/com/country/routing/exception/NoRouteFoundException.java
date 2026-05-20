package com.country.routing.exception;

public class NoRouteFoundException extends RuntimeException {

    private final String origin;
    private final String destination;

    public NoRouteFoundException(String origin, String destination) {
        super(String.format("No land route found from %s to %s", origin, destination));
        this.origin = origin;
        this.destination = destination;
    }

    public String getOrigin() {
        return origin;
    }

    public String getDestination() {
        return destination;
    }
}
