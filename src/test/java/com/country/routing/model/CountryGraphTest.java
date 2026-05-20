package com.country.routing.model;

import com.country.routing.model.CountryGraph;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CountryGraphTest {

    private CountryGraph graph;

    @BeforeEach
    void setUp() {
        graph = new CountryGraph();
    }

    @Test
    void addBorder_AddsBidirectionalConnection() {
        graph.addBorder("CZE", "AUT");

        assertThat(graph.getNeighbors("CZE")).contains("AUT");
        assertThat(graph.getNeighbors("AUT")).contains("CZE");
    }

    @Test
    void addCountry_WithBorders_AddsAllConnections() {
        graph.addCountry("CZE", List.of("AUT", "DEU", "POL"));

        assertThat(graph.getNeighbors("CZE"))
                .containsExactlyInAnyOrder("AUT", "DEU", "POL");
        assertThat(graph.getNeighbors("AUT")).contains("CZE");
        assertThat(graph.getNeighbors("DEU")).contains("CZE");
        assertThat(graph.getNeighbors("POL")).contains("CZE");
    }

    @Test
    void getNeighbors_ExistingCountry_ReturnsNeighbors() {
        graph.addBorder("CZE", "AUT");
        graph.addBorder("CZE", "DEU");

        Set<String> neighbors = graph.getNeighbors("CZE");

        assertThat(neighbors).containsExactlyInAnyOrder("AUT", "DEU");
    }

    @Test
    void getNeighbors_NonExistingCountry_ReturnsEmptySet() {
        Set<String> neighbors = graph.getNeighbors("XXX");

        assertThat(neighbors).isEmpty();
    }

    @Test
    void hasCountry_ExistingCountry_ReturnsTrue() {
        graph.addBorder("CZE", "AUT");

        assertThat(graph.hasCountry("CZE")).isTrue();
        assertThat(graph.hasCountry("AUT")).isTrue();
    }

    @Test
    void hasCountry_NonExistingCountry_ReturnsFalse() {
        assertThat(graph.hasCountry("XXX")).isFalse();
    }

    @Test
    void getAllCountries_ReturnsAllCountries() {
        graph.addBorder("CZE", "AUT");
        graph.addBorder("DEU", "FRA");

        Set<String> countries = graph.getAllCountries();

        assertThat(countries).containsExactlyInAnyOrder("CZE", "AUT", "DEU", "FRA");
    }

    @Test
    void size_ReturnsNumberOfCountries() {
        graph.addBorder("CZE", "AUT");
        graph.addBorder("DEU", "FRA");

        assertThat(graph.size()).isEqualTo(4);
    }

    @Test
    void addCountry_WithNullBorders_DoesNotThrow() {
        graph.addCountry("ISL", null);

        assertThat(graph.hasCountry("ISL")).isTrue();
        assertThat(graph.getNeighbors("ISL")).isEmpty();
    }

    @Test
    void addCountry_WithEmptyBorders_AddsCountry() {
        graph.addCountry("ISL", List.of());

        assertThat(graph.hasCountry("ISL")).isTrue();
        assertThat(graph.getNeighbors("ISL")).isEmpty();
    }
}
