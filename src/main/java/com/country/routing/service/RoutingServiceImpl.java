package com.country.routing.service;

import com.country.routing.dto.RouteResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoutingServiceImpl implements RoutingService {

    private final PathFinder pathFinder;

    public RoutingServiceImpl(PathFinder pathFinder) {
        this.pathFinder = pathFinder;
    }

    @Override
    public RouteResponse findRoute(String origin, String destination) {
        if (origin.equals(destination)) {
            throw new IllegalArgumentException("Origin and destination must be different");
        }

        List<String> path = pathFinder.findPath(origin, destination);

        return new RouteResponse(path);
    }
}
