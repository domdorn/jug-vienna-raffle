package com.dominikdorn.javavienna.portal.usecase.company.impl;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.SponsorshipRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.port.out.CompanyPort;
import com.dominikdorn.javavienna.portal.port.out.SpeakerPort;
import com.dominikdorn.javavienna.portal.port.out.SponsorshipPort;
import com.dominikdorn.javavienna.portal.port.out.TalkPort;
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
    
    private final CompanyPort companyPort;
    private final SpeakerPort speakerPort;
    private final TalkPort talkPort;
    private final SponsorshipPort sponsorshipPort;
    
    @Override
    public CompanyCardsWithSpeakersViewData execute(Input input) {
        // Get all companies
        List<CompanyRecord> companies = companyPort.findAll();
        
        // Filter if needed
        if (input.filterSponsorsOnly()) {
            companies = companies.stream()
                .filter(company -> wasCompanyEverSponsor(company.id()))
                .collect(Collectors.toList());
        }
        
        // Create card data for each company
        List<CompanyCardData> companyCards = companies.stream()
            .map(this::createCompanyCardData)
            .sorted(this::compareCompanies)
            .collect(Collectors.toList());
        
        return new CompanyCardsWithSpeakersViewData(companyCards);
    }
    
    private CompanyCardData createCompanyCardData(CompanyRecord company) {
        // Get all speaker-company relationships
        List<SpeakerCompanyRecord> allSpeakerCompanies = companyPort.findSpeakerCompaniesByCompanyId(company.id());
        
        // Calculate total unique talk count
        int totalTalkCount = calculateUniqueTalkCount(allSpeakerCompanies);
        
        // Get current speakers with their details
        List<CurrentSpeakerData> currentSpeakers = allSpeakerCompanies.stream()
            .filter(sc -> sc.endDate() == null) // Current speakers only
            .map(this::createCurrentSpeakerData)
            .filter(Objects::nonNull)
            .sorted(Comparator.comparing(CurrentSpeakerData::speakerName))
            .collect(Collectors.toList());
        
        // Get sponsorship status
        boolean isCurrentSponsor = isCompanyCurrentSponsor(company.id());
        boolean wasSponsor = wasCompanyEverSponsor(company.id());
        
        return new CompanyCardData(
            company.id(),
            company.name(),
            company.description(),
            company.logoUrl(),
            company.logoImageUuid(),
            company.websiteUrl(),
            totalTalkCount,
            isCurrentSponsor,
            wasSponsor,
            currentSpeakers
        );
    }
    
    private CurrentSpeakerData createCurrentSpeakerData(SpeakerCompanyRecord speakerCompany) {
        Optional<SpeakerRecord> speakerOpt = speakerPort.findById(speakerCompany.speakerId());
        if (speakerOpt.isEmpty()) {
            return null;
        }
        
        SpeakerRecord speaker = speakerOpt.get();
        List<TalkRecord> talks = talkPort.findBySpeakerId(speaker.id());
        
        return new CurrentSpeakerData(
            speaker.id(),
            speaker.name(),
            speakerCompany.jobTitle(),
            talks.size()
        );
    }
    
    private int calculateUniqueTalkCount(List<SpeakerCompanyRecord> speakerCompanies) {
        Set<Long> uniqueTalkIds = new HashSet<>();
        
        for (SpeakerCompanyRecord speakerCompany : speakerCompanies) {
            List<TalkRecord> talks = talkPort.findBySpeakerId(speakerCompany.speakerId());
            for (TalkRecord talk : talks) {
                if (talk.id() != null) {
                    uniqueTalkIds.add(talk.id());
                }
            }
        }
        
        return uniqueTalkIds.size();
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
    
    private boolean isCompanyCurrentSponsor(Long companyId) {
        List<SponsorshipRecord> currentSponsors = sponsorshipPort.findCurrentSponsors();
        return currentSponsors.stream()
            .anyMatch(s -> s.companyId().equals(companyId));
    }
    
    private boolean wasCompanyEverSponsor(Long companyId) {
        List<SponsorshipRecord> sponsorships = sponsorshipPort.findByCompanyId(companyId);
        return !sponsorships.isEmpty();
    }
}