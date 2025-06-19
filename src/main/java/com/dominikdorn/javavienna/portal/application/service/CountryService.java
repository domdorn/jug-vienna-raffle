package com.dominikdorn.javavienna.portal.application.service;

import com.dominikdorn.javavienna.portal.domain.model.CountryRecord;
import com.dominikdorn.javavienna.portal.port.out.CountryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CountryService {

    private final CountryPort countryPort;

    public List<CountryRecord> fetchCountryList() {
        return countryPort.fetchCountryList();
    }

    public List<CountryRecord> searchCountriesByPrefix(String prefix) {
        return countryPort.searchCountriesByPrefix(prefix);
    }
}
