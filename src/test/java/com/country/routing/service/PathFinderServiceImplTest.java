package com.country.routing.service;

import com.country.routing.exception.CountryNotFoundException;
import com.country.routing.model.CountryGraph;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PathFinderServiceImplTest {

    private CountryGraph graph;
    private PathFinder pathFinder;

    @BeforeEach
    void setUp() {
        graph = new CountryGraph();

        graph.addBorder("CZE", "AUT");
        graph.addBorder("CZE", "DEU");
        graph.addBorder("CZE", "POL");
        graph.addBorder("AUT", "DEU");
        graph.addBorder("AUT", "ITA");
        graph.addBorder("AUT", "HUN");
        graph.addBorder("DEU", "FRA");
        graph.addBorder("ITA", "FRA");
        graph.addBorder("USA", "CAN");
        graph.addBorder("CAN", "MEX");

        pathFinder = new PathFinderServiceImpl(graph);
    }

    @Test
    void findPath_DirectNeighbors_ReturnsDirectRoute() {
        List<String> path = pathFinder.findPath("CZE", "AUT");

        assertThat(path).containsExactly("CZE", "AUT");
    }

    @Test
    void findPath_MultipleHops_ReturnsShortestRoute() {
        List<String> path = pathFinder.findPath("CZE", "ITA");

        assertThat(path).containsExactly("CZE", "AUT", "ITA");
    }

    @Test
    void findPath_AlternativeRoute_ReturnsShortest() {
        List<String> path = pathFinder.findPath("CZE", "FRA");

        assertThat(path).containsExactly("CZE", "DEU", "FRA");
    }

    @Test
    void findPath_NoRoute_ThrowsNoRouteFoundException() {
        CountryGraph disconnectedGraph = new CountryGraph();
        disconnectedGraph.addCountry("CZE", List.of());
        disconnectedGraph.addCountry("USA", List.of());

        PathFinder disconnectedFinder = new PathFinderServiceImpl(disconnectedGraph);

        assertThatThrownBy(() -> disconnectedFinder.findPath("CZE", "USA"))
                .hasMessageContaining("No land route found from CZE to USA");
    }

    @Test
    void findPath_InvalidOrigin_ThrowsException() {
        assertThatThrownBy(() -> pathFinder.findPath("XXX", "CZE"))
                .isInstanceOf(CountryNotFoundException.class)
                .hasMessageContaining("Country not found: XXX");
    }

    @Test
    void findPath_InvalidDestination_ThrowsException() {
        assertThatThrownBy(() -> pathFinder.findPath("CZE", "XXX"))
                .isInstanceOf(CountryNotFoundException.class)
                .hasMessageContaining("Country not found: XXX");
    }

    @Test
    void findPath_LongRoute_ReturnsCorrectPath() {
        List<String> path = pathFinder.findPath("POL", "ITA");

        assertThat(path).contains("POL", "CZE", "AUT", "ITA");
    }

    @Test
    void findPath_IslandNation_NoLandRoute() {
        CountryGraph islandGraph = new CountryGraph();
        islandGraph.addCountry("JPN", List.of());
        islandGraph.addCountry("CZE", List.of("AUT"));
        islandGraph.addCountry("AUT", List.of("CZE"));

        PathFinder islandFinder = new PathFinderServiceImpl(islandGraph);

        assertThatThrownBy(() -> islandFinder.findPath("JPN", "CZE"))
                .hasMessageContaining("No land route found from JPN to CZE");
    }
}
