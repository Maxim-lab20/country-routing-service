package com.country.routing.config;

import com.country.routing.model.CountryGraph;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.util.List;

@TestConfiguration
public class TestCountryDataConfig {

    @Bean
    @Primary
    public CountryGraph testCountryGraph() {
        CountryGraph graph = new CountryGraph();

        // European countries
        graph.addBorder("CZE", "AUT");
        graph.addBorder("CZE", "DEU");
        graph.addBorder("CZE", "POL");
        graph.addBorder("CZE", "SVK");

        graph.addBorder("AUT", "DEU");
        graph.addBorder("AUT", "ITA");
        graph.addBorder("AUT", "HUN");
        graph.addBorder("AUT", "SVK");
        graph.addBorder("AUT", "CHE");

        graph.addBorder("DEU", "FRA");
        graph.addBorder("DEU", "POL");
        graph.addBorder("DEU", "CHE");
        graph.addBorder("DEU", "NLD");
        graph.addBorder("DEU", "BEL");

        graph.addBorder("FRA", "BEL");
        graph.addBorder("FRA", "CHE");
        graph.addBorder("FRA", "ITA");
        graph.addBorder("FRA", "ESP");

        graph.addBorder("ITA", "CHE");
        graph.addBorder("ITA", "SVN");
        graph.addBorder("ITA", "AUT");

        graph.addBorder("ESP", "PRT");

        graph.addBorder("SVK", "HUN");
        graph.addBorder("SVK", "POL");

        graph.addBorder("SVN", "HUN");
        graph.addBorder("SVN", "HRV");

        graph.addBorder("HRV", "HUN");

        graph.addBorder("POL", "NLD");

        // Nordic countries
        graph.addBorder("FIN", "SWE");
        graph.addBorder("FIN", "NOR");
        graph.addBorder("SWE", "NOR");
        graph.addBorder("SWE", "DNK");
        graph.addBorder("DNK", "DEU");
        graph.addBorder("NOR", "SWE");

        // North American countries
        graph.addBorder("USA", "CAN");
        graph.addBorder("USA", "MEX");

        graph.addBorder("CAN", "MEX");

        // Island nations (no borders)
        graph.addCountry("JPN", List.of());
        graph.addCountry("AUS", List.of());
        graph.addCountry("GBR", List.of());
        graph.addCountry("ISL", List.of());

        return graph;
    }
}
