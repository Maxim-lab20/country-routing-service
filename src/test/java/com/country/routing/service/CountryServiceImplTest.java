package com.country.routing.service;

import com.country.routing.dto.CountryData;
import com.country.routing.exception.CountryNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CountryServiceImplTest {

    private static final String TEST_JSON = "["
            + "{\"cca3\":\"USA\",\"borders\":[\"CAN\",\"MEX\"]},"
            + "{\"cca3\":\"CAN\",\"borders\":[\"USA\"]},"
            + "{\"cca3\":\"CZE\",\"borders\":[\"AUT\",\"DEU\",\"POL\",\"SVK\"]},"
            + "{\"cca3\":\"AUT\",\"borders\":[\"CZE\",\"DEU\",\"ITA\",\"HUN\"]},"
            + "{\"cca3\":\"ISL\",\"borders\":[]}"
            + "]";

    private CountryServiceImpl countryService;
    private WebClient webClient;
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;
    private WebClient.RequestHeadersSpec requestHeadersSpec;
    private WebClient.ResponseSpec responseSpec;

    @BeforeEach
    void setUp() {
        webClient = mock(WebClient.class);
        requestHeadersUriSpec = mock(WebClient.RequestHeadersUriSpec.class);
        requestHeadersSpec = mock(WebClient.RequestHeadersSpec.class);
        responseSpec = mock(WebClient.ResponseSpec.class);

        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(String.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just(TEST_JSON));

        countryService = new CountryServiceImpl(webClient, "https://test.com/countries.json");
        countryService.loadCountries();
    }

    @Test
    void getCountry_WhenCountryExists_ReturnsCountry() {
        CountryData result = countryService.getCountry("USA");

        assertThat(result.getCca3()).isEqualTo("USA");
        assertThat(result.getBorders()).containsExactly("CAN", "MEX");
    }

    @Test
    void getCountry_WhenCountryDoesNotExist_ThrowsException() {
        assertThatThrownBy(() -> countryService.getCountry("XXX"))
                .isInstanceOf(CountryNotFoundException.class)
                .hasMessageContaining("Country XXX not found");
    }

    @Test
    void countryExists_WhenCountryExists_ReturnsTrue() {
        boolean result = countryService.countryExists("CZE");

        assertThat(result).isTrue();
    }

    @Test
    void countryExists_WhenCountryDoesNotExist_ReturnsFalse() {
        boolean result = countryService.countryExists("JPN");

        assertThat(result).isFalse();
    }

    @Test
    void getBorders_WhenCountryHasBorders_ReturnsBorders() {
        List<String> borders = countryService.getBorders("CZE");

        assertThat(borders).containsExactly("AUT", "DEU", "POL", "SVK");
    }

    @Test
    void getBorders_WhenCountryHasNoBorders_ReturnsEmptyList() {
        List<String> borders = countryService.getBorders("ISL");

        assertThat(borders).isEmpty();
    }

    @Test
    void getBorders_WhenCountryDoesNotExist_ReturnsEmptyList() {
        List<String> borders = countryService.getBorders("XXX");

        assertThat(borders).isEmpty();
    }

    @Test
    void getAllCountries_ReturnsAllCountries() {
        var allCountries = countryService.getAllCountries();

        assertThat(allCountries).hasSize(5);
        assertThat(allCountries).anyMatch(c -> c.getCca3().equals("USA"));
        assertThat(allCountries).anyMatch(c -> c.getCca3().equals("CAN"));
        assertThat(allCountries).anyMatch(c -> c.getCca3().equals("CZE"));
    }

    @Test
    void getAllCountries_ReturnsUnmodifiableCollection() {
        var allCountries = countryService.getAllCountries();

        assertThatThrownBy(() -> allCountries.clear())
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void loadCountries_ParsesMultipleCountries() {
        assertThat(countryService.countryExists("USA")).isTrue();
        assertThat(countryService.countryExists("CAN")).isTrue();
        assertThat(countryService.countryExists("CZE")).isTrue();
        assertThat(countryService.countryExists("AUT")).isTrue();
        assertThat(countryService.countryExists("ISL")).isTrue();
    }
}
