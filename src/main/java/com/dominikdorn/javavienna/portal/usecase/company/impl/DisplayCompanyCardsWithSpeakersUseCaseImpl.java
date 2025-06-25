package com.dominikdorn.javavienna.portal.usecase.company.impl;

import com.dominikdorn.javavienna.portal.port.out.CompanyCardsQueryPort;
import com.dominikdorn.javavienna.portal.usecase.company.DisplayCompanyCardsWithSpeakersUseCase;
import com.dominikdorn.javavienna.portal.usecase.company.dto.CompanyCardsWithSpeakersViewData;
import com.dominikdorn.javavienna.portal.usecase.company.dto.CompanyCardsWithSpeakersViewData.CompanyCardData;
import com.dominikdorn.javavienna.portal.usecase.company.dto.CompanyCardsWithSpeakersViewData.CurrentSpeakerData;
import lombok.RequiredArgsConstructor;
import org.jdbi.v3.core.Jdbi;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DisplayCompanyCardsWithSpeakersUseCaseImpl implements DisplayCompanyCardsWithSpeakersUseCase {
    
    private final CompanyCardsQueryPort companyCardsQueryPort;
    private final Jdbi jdbi;
    
    @Override
    public CompanyCardsWithSpeakersViewData execute(Input input) {
        List<CompanyCardsQueryPort.CompanyCard> companies;
        
        if (input.filterSponsorsOnly()) {
            companies = companyCardsQueryPort.findSponsorCompaniesWithSpeakersAndStats();
        } else {
            companies = companyCardsQueryPort.findAllCompaniesWithSpeakersAndStats();
        }
        
        // Fetch last talk dates for all companies
        Map<Long, OffsetDateTime> lastTalkDates = fetchLastTalkDates(companies);
        
        // Transform to view data - direct mapping!
        List<CompanyCardData> companyCards = companies.stream()
            .map(this::mapToCompanyCardData)
            .sorted((c1, c2) -> compareCompanies(c1, c2, lastTalkDates))
            .collect(Collectors.toList());
        
        return new CompanyCardsWithSpeakersViewData(companyCards);
    }
    
    private Map<Long, OffsetDateTime> fetchLastTalkDates(List<CompanyCardsQueryPort.CompanyCard> companies) {
        if (companies.isEmpty()) {
            return Collections.emptyMap();
        }
        
        List<Long> companyIds = companies.stream()
            .map(CompanyCardsQueryPort.CompanyCard::id)
            .collect(Collectors.toList());
        
        return jdbi.withHandle(handle -> 
            handle.createQuery("""
                SELECT 
                    c.id as company_id,
                    MAX(CASE 
                        WHEN e.start_date_time::date >= sc.start_date 
                        AND (sc.end_date IS NULL OR e.start_date_time::date <= sc.end_date)
                        THEN e.start_date_time 
                    END) as last_talk_date
                FROM company c
                LEFT JOIN speaker_company sc ON c.id = sc.company_id
                LEFT JOIN speaker s ON sc.speaker_id = s.id
                LEFT JOIN talk_speaker ts ON s.id = ts.speaker_id
                LEFT JOIN talk t ON ts.talk_id = t.id
                LEFT JOIN event e ON t.event_id = e.id
                WHERE c.id IN (<companyIds>)
                GROUP BY c.id
                """)
                .bindList("companyIds", companyIds)
                .map((rs, ctx) -> {
                    Long companyId = rs.getLong("company_id");
                    OffsetDateTime lastTalkDate = rs.getObject("last_talk_date", OffsetDateTime.class);
                    return lastTalkDate != null ? Map.entry(companyId, lastTalkDate) : null;
                })
                .filter(entry -> entry != null)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue))
        );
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
    
    private int compareCompanies(CompanyCardData c1, CompanyCardData c2, Map<Long, OffsetDateTime> lastTalkDates) {
        // Current sponsors first
        if (c1.isCurrentSponsor() && !c2.isCurrentSponsor()) return -1;
        if (!c1.isCurrentSponsor() && c2.isCurrentSponsor()) return 1;
        
        // Then by talk count (descending)
        int talkComparison = Integer.compare(c2.totalTalkCount(), c1.totalTalkCount());
        if (talkComparison != 0) return talkComparison;
        
        // If talk counts are equal, past sponsors come before non-sponsors
        if (c1.wasSponsor() && !c2.wasSponsor()) return -1;
        if (!c1.wasSponsor() && c2.wasSponsor()) return 1;
        
        // Then sort by last talk date (more recent first)
        OffsetDateTime date1 = lastTalkDates.get(c1.id());
        OffsetDateTime date2 = lastTalkDates.get(c2.id());
        
        if (date1 != null && date2 != null) {
            int dateComparison = date2.compareTo(date1); // Descending order (newer first)
            if (dateComparison != 0) return dateComparison;
        } else if (date1 != null && date2 == null) {
            return -1; // Companies with talks come before those without
        } else if (date1 == null && date2 != null) {
            return 1;
        }
        
        // Finally by name
        return c1.name().compareToIgnoreCase(c2.name());
    }
}