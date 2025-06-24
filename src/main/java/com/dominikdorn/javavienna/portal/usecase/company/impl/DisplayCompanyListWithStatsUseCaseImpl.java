package com.dominikdorn.javavienna.portal.usecase.company.impl;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SponsorshipRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.port.out.CompanyWritePort;
import com.dominikdorn.javavienna.portal.port.out.SponsorshipPort;
import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;
import com.dominikdorn.javavienna.portal.usecase.company.DisplayCompanyListWithStatsUseCase;
import com.dominikdorn.javavienna.portal.usecase.company.dto.CompanyListWithStatsViewData;
import com.dominikdorn.javavienna.portal.usecase.company.dto.CompanyListWithStatsViewData.CompanyWithStats;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DisplayCompanyListWithStatsUseCaseImpl implements DisplayCompanyListWithStatsUseCase {
    
    private final CompanyWritePort companyWritePort;
    private final TalkWritePort talkWritePort;
    private final SponsorshipPort sponsorshipPort;
    
    @Override
    public CompanyListWithStatsViewData execute(Input input) {
        // Get all companies
        List<CompanyRecord> companies = companyWritePort.findAll();
        
        // Filter if needed
        if (input.filterSponsorsOnly()) {
            companies = companies.stream()
                .filter(company -> wasCompanyEverSponsor(company.id()))
                .collect(Collectors.toList());
        }
        
        // Calculate stats for each company
        List<CompanyWithStats> companiesWithStats = companies.stream()
            .map(this::createCompanyWithStats)
            .sorted(this::compareCompanies)
            .collect(Collectors.toList());
        
        return new CompanyListWithStatsViewData(companiesWithStats);
    }
    
    private CompanyWithStats createCompanyWithStats(CompanyRecord company) {
        // Get speaker counts
        List<SpeakerCompanyRecord> allSpeakers = companyWritePort.findSpeakerCompaniesByCompanyId(company.id());
        int totalSpeakerCount = allSpeakers.size();
        int currentSpeakerCount = (int) allSpeakers.stream()
            .filter(sc -> sc.endDate() == null)
            .count();
        
        // Calculate unique talk count
        int totalTalkCount = calculateUniqueTalkCount(company.id(), allSpeakers);
        
        // Get sponsorship status
        boolean isCurrentSponsor = isCompanyCurrentSponsor(company.id());
        boolean wasSponsor = wasCompanyEverSponsor(company.id());
        
        return new CompanyWithStats(
            company.id(),
            company.name(),
            company.description(),
            company.logoUrl(),
            company.websiteUrl(),
            currentSpeakerCount,
            totalSpeakerCount,
            totalTalkCount,
            isCurrentSponsor,
            wasSponsor,
            company.createdAt(),
            company.updatedAt()
        );
    }
    
    /**
     * Calculate the number of unique talks for a company.
     * This counts each talk only once, even if multiple speakers from the company participated.
     */
    private int calculateUniqueTalkCount(Long companyId, List<SpeakerCompanyRecord> speakerCompanies) {
        // Use a set to track unique talk IDs
        Set<Long> uniqueTalkIds = new HashSet<>();
        
        for (SpeakerCompanyRecord speakerCompany : speakerCompanies) {
            // Get all talks for this speaker
            List<TalkRecord> talks = talkWritePort.findBySpeakerId(speakerCompany.speakerId());
            
            // Add all talk IDs to the set - duplicates will be automatically ignored
            for (TalkRecord talk : talks) {
                if (talk.id() != null) {
                    uniqueTalkIds.add(talk.id());
                }
            }
        }
        
        return uniqueTalkIds.size();
    }
    
    private int compareCompanies(CompanyWithStats c1, CompanyWithStats c2) {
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