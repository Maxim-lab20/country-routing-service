package com.country.routing.service;

import com.country.routing.dto.RouteResponse;
import com.country.routing.exception.NoRouteFoundException;
import com.country.routing.model.CountryGraph;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RoutingServiceTest {

    private CountryGraph graph;
    private PathFinder pathFinder;
    private RoutingService routingService;

    @BeforeEach
    void setUp() {
        graph = new CountryGraph();

        graph.addBorder("CZE", "AUT");
        graph.addBorder("CZE", "DEU");
        graph.addBorder("AUT", "ITA");
        graph.addBorder("AUT", "HUN");
        graph.addBorder("DEU", "FRA");
        graph.addBorder("USA", "CAN");

        pathFinder = new PathFinderServiceImpl(graph);
        routingService = new RoutingServiceImpl(pathFinder);
    }

    @Test
    void findRoute_ValidRoute_ReturnsRouteResponse() {
        RouteResponse response = routingService.findRoute("CZE", "ITA");

        assertThat(response.getRoute()).containsExactly("CZE", "AUT", "ITA");
    }

    @Test
    void findRoute_DirectNeighbor_ReturnsDirectRoute() {
        RouteResponse response = routingService.findRoute("CZE", "AUT");

        assertThat(response.getRoute()).containsExactly("CZE", "AUT");
    }

    @Test
    void findRoute_SameOriginAndDestination_ThrowsException() {
        assertThatThrownBy(() -> routingService.findRoute("CZE", "CZE"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Origin and destination must be different");
    }

    @Test
    void findRoute_NoRoute_ThrowsNoRouteFoundException() {
        CountryGraph disconnectedGraph = new CountryGraph();
        disconnectedGraph.addCountry("CZE", List.of());
        disconnectedGraph.addCountry("JPN", List.of());

        PathFinder disconnectedPathFinder = new PathFinderServiceImpl(disconnectedGraph);
        RoutingService disconnectedService = new RoutingServiceImpl(disconnectedPathFinder);

        assertThatThrownBy(() -> disconnectedService.findRoute("CZE", "JPN"))
                .isInstanceOf(NoRouteFoundException.class)
                .hasMessageContaining("No land route found from CZE to JPN");
    }

    @Test
    void findRoute_MultiHopRoute_ReturnsShortestPath() {
        RouteResponse response = routingService.findRoute("CZE", "FRA");

        assertThat(response.getRoute()).containsExactly("CZE", "DEU", "FRA");
    }

    @Test
    void findRoute_ThroughMultipleCountries_ReturnsCorrectPath() {
        RouteResponse response = routingService.findRoute("CZE", "HUN");

        assertThat(response.getRoute()).containsExactly("CZE", "AUT", "HUN");
    }
}
