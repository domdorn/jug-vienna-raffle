package com.dominikdorn.javavienna.portal.usecase.company.impl;

import com.dominikdorn.javavienna.portal.port.out.CompanyCardsQueryPort;
import com.dominikdorn.javavienna.portal.usecase.company.DisplayCompanyCardsWithSpeakersUseCase;
import com.dominikdorn.javavienna.portal.usecase.company.dto.CompanyCardsWithSpeakersViewData;
import com.dominikdorn.javavienna.portal.usecase.company.dto.CompanyCardsWithSpeakersViewData.CompanyCardData;
import com.dominikdorn.javavienna.portal.usecase.company.dto.CompanyCardsWithSpeakersViewData.CurrentSpeakerData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DisplayCompanyCardsWithSpeakersUseCaseImpl implements DisplayCompanyCardsWithSpeakersUseCase {
    
    private final CompanyCardsQueryPort companyCardsQueryPort;
    
    @Override
    public CompanyCardsWithSpeakersViewData execute(Input input) {
        List<CompanyCardsQueryPort.CompanyCard> companies;
        
        if (input.filterSponsorsOnly()) {
            companies = companyCardsQueryPort.findSponsorCompaniesWithSpeakersAndStats();
        } else {
            companies = companyCardsQueryPort.findAllCompaniesWithSpeakersAndStats();
        }
        
        // Transform to view data - direct mapping!
        List<CompanyCardData> companyCards = companies.stream()
            .map(this::mapToCompanyCardData)
            .sorted(this::compareCompanies)
            .collect(Collectors.toList());
        
        return new CompanyCardsWithSpeakersViewData(companyCards);
    }
    
    private CompanyCardData mapToCompanyCardData(CompanyCardsQueryPort.CompanyCard company) {
        // Map current speakers
        List<CurrentSpeakerData> currentSpeakers = company.currentSpeakers().stream()
            .map(speaker -> new CurrentSpeakerData(
                speaker.id(),
                speaker.name(),
                speaker.jobTitle(),
                speaker.talkCount()
            ))
            .collect(Collectors.toList());
        
        return new CompanyCardData(
            company.id(),
            company.name(),
            company.description(),
            company.logoUrl(),
            company.logoImageUuid(),
            company.websiteUrl(),
            company.totalTalkCount(),
            company.currentSponsor(),
            company.pastSponsor(),
            currentSpeakers
        );
    }
    
    private int compareCompanies(CompanyCardData c1, CompanyCardData c2) {
        // Current sponsors first
        if (c1.isCurrentSponsor() && !c2.isCurrentSponsor()) return -1;
        if (!c1.isCurrentSponsor() && c2.isCurrentSponsor()) return 1;
        
        // Then by talk count (descending)
        int talkComparison = Integer.compare(c2.totalTalkCount(), c1.totalTalkCount());
        if (talkComparison != 0) return talkComparison;
        
        // Finally by name
        return c1.name().compareToIgnoreCase(c2.name());
    }
}