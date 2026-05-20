package com.country.routing.service;

import com.country.routing.dto.CountryData;
import com.country.routing.exception.CountryNotFoundException;
import com.country.routing.exception.RoutingServiceException;
import jakarta.annotation.PostConstruct;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CountryServiceImpl implements CountryService {

    private static final Logger logger = LogManager.getLogger(CountryServiceImpl.class);

    private final Map<String, CountryData> countries = new HashMap<>();
    private final WebClient webClient;
    private final String countriesDataUrl;

    public CountryServiceImpl(WebClient webClient, @Value("${country.data.url}") String countriesDataUrl) {
        this.webClient = webClient;
        this.countriesDataUrl = countriesDataUrl;
    }

    @PostConstruct
    public void loadCountries() {
        try {
            logger.info("Loading countries data from: {}", countriesDataUrl);

            String jsonResponse = webClient.get()
                    .uri(countriesDataUrl)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            List<CountryData> countryList = mapper.readValue(jsonResponse,
                    new com.fasterxml.jackson.core.type.TypeReference<List<CountryData>>() {});

            if (countryList != null) {
                for (CountryData country : countryList) {
                    if (country.getCca3() != null) {
                        countries.put(country.getCca3(), country);
                    }
                }
            }

            logger.info("Successfully loaded {} countries", countries.size());

        } catch (Exception e) {
            logger.error("Failed to load countries data", e);
            throw new RoutingServiceException("Failed to load countries data", "DATA_LOAD_ERROR", e);
        }
    }

    @Override
    public CountryData getCountry(String cca3) {
        CountryData country = countries.get(cca3);
        if (country == null) {
            throw new CountryNotFoundException("Country " + cca3 + " not found");
        }
        return country;
    }

    @Override
    public Collection<CountryData> getAllCountries() {
        return Collections.unmodifiableCollection(countries.values());
    }

    @Override
    public boolean countryExists(String cca3) {
        return countries.containsKey(cca3);
    }

    @Override
    public List<String> getBorders(String cca3) {
        CountryData country = countries.get(cca3);
        return country != null && country.getBorders() != null
            ? country.getBorders()
            : List.of();
    }

    Map<String, CountryData> getCountries() {
        return countries;
    }
}
