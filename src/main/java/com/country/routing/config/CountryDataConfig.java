package com.country.routing.config;

import com.country.routing.model.Country;
import com.country.routing.model.CountryGraph;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.util.List;

@Configuration
public class CountryDataConfig {

    private static final Logger log = LogManager.getLogger(CountryDataConfig.class);

    @Value("${country.data.url}")
    private String countryDataUrl;

    @Bean
    public WebClient webClient() {
        HttpClient httpClient = HttpClient.create()
                .responseTimeout(java.time.Duration.ofSeconds(30));

        return WebClient.builder()
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(10 * 1024 * 1024))
                .build();
    }

    @Bean
    public CountryGraph countryGraph(WebClient webClient, ObjectMapper objectMapper) {
        CountryGraph graph = new CountryGraph();

        try {
            String json = webClient.get()
                    .uri(countryDataUrl)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            List<Country> countries = objectMapper.readValue(json, new TypeReference<List<Country>>() {});

            for (Country country : countries) {
                if (country.getCca3() != null) {
                    graph.addCountry(country.getCca3(), country.getBorders());
                }
            }

            log.info("Loaded {} countries into graph", graph.size());

        } catch (Exception e) {
            log.error("Failed to load country data: {}", e.getMessage(), e);
            throw new RuntimeException("Could not initialize country graph", e);
        }

        return graph;
    }

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}
