package com.dominikdorn.javavienna.portal.port.out;

import com.dominikdorn.javavienna.portal.domain.model.CountryRecord;

import java.util.List;

public interface CountryPort {
    List<CountryRecord> fetchCountryList();
    List<CountryRecord> searchCountriesByPrefix(String prefix);
}