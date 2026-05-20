package com.country.routing.service;

import com.country.routing.dto.CountryData;

import java.util.Collection;
import java.util.List;

public interface CountryService {

    CountryData getCountry(String cca3);

    Collection<CountryData> getAllCountries();

    boolean countryExists(String cca3);

    List<String> getBorders(String cca3);
}
