package com.country.routing.service;

import com.country.routing.dto.RouteResponse;

public interface RoutingService {

    RouteResponse findRoute(String origin, String destination);
}
