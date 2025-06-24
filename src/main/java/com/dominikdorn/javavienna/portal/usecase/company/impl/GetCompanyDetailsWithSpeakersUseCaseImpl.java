package com.dominikdorn.javavienna.portal.usecase.company.impl;

import com.dominikdorn.javavienna.portal.domain.model.*;
import com.dominikdorn.javavienna.portal.port.out.CompanyWritePort;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;
import com.dominikdorn.javavienna.portal.usecase.company.GetCompanyDetailsWithSpeakersUseCase;
import com.dominikdorn.javavienna.portal.usecase.company.dto.CompanyDetailsWithSpeakersViewData;
import com.dominikdorn.javavienna.portal.usecase.company.dto.CompanyDetailsWithSpeakersViewData.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetCompanyDetailsWithSpeakersUseCaseImpl implements GetCompanyDetailsWithSpeakersUseCase {
    
    private final CompanyWritePort companyWritePort;
    private final SpeakerWritePort speakerWritePort;
    private final TalkWritePort talkWritePort;
    private final EventDraftPort eventDraftPort;
    
    @Override
    public CompanyDetailsWithSpeakersViewData execute(Input input) {
        // Get company details
        CompanyRecord company = companyWritePort.findById(input.companyId())
            .orElseThrow(() -> new IllegalArgumentException("Company not found: " + input.companyId()));
        
        // Get all speaker-company relationships
        List<SpeakerCompanyRecord> allSpeakerCompanies = companyWritePort.findSpeakerCompaniesByCompanyId(company.id());
        
        // Separate current and past speakers
        List<SpeakerCompanyRecord> currentSpeakerCompanies = allSpeakerCompanies.stream()
            .filter(sc -> sc.endDate() == null)
            .collect(Collectors.toList());
        
        List<SpeakerCompanyRecord> pastSpeakerCompanies = allSpeakerCompanies.stream()
            .filter(sc -> sc.endDate() != null)
            .collect(Collectors.toList());
        
        // Get all events for date lookups
        List<EventDraftRecord> allEvents = eventDraftPort.getAllEventDrafts();
        Map<Long, OffsetDateTime> eventDates = allEvents.stream()
            .filter(e -> e.startDateTime() != null)
            .collect(Collectors.toMap(EventDraftRecord::id, EventDraftRecord::startDateTime));
        
        // Convert to view data
        List<SpeakerWithEmployment> currentSpeakers = currentSpeakerCompanies.stream()
            .map(sc -> createSpeakerWithEmployment(sc, eventDates))
            .filter(Objects::nonNull)
            .sorted(Comparator.comparing(SpeakerWithEmployment::speakerName))
            .collect(Collectors.toList());
        
        // For past speakers, only include those who gave talks during their employment
        List<SpeakerWithEmployment> pastSpeakersWithTalks = pastSpeakerCompanies.stream()
            .map(sc -> createSpeakerWithEmployment(sc, eventDates))
            .filter(Objects::nonNull)
            .filter(s -> s.talks().stream().anyMatch(TalkSummary::duringEmployment))
            .sorted(Comparator.comparing(SpeakerWithEmployment::speakerName))
            .collect(Collectors.toList());
        
        CompanyDetails companyDetails = new CompanyDetails(
            company.id(),
            company.name(),
            company.description(),
            company.logoUrl(),
            company.logoImageUuid(),
            company.websiteUrl(),
            company.createdAt(),
            company.updatedAt()
        );
        
        return new CompanyDetailsWithSpeakersViewData(
            companyDetails,
            currentSpeakers,
            pastSpeakersWithTalks
        );
    }
    
    private SpeakerWithEmployment createSpeakerWithEmployment(
            SpeakerCompanyRecord speakerCompany, 
            Map<Long, OffsetDateTime> eventDates) {
        
        Optional<SpeakerRecord> speakerOpt = speakerWritePort.findById(speakerCompany.speakerId());
        if (speakerOpt.isEmpty()) {
            return null;
        }
        
        SpeakerRecord speaker = speakerOpt.get();
        
        // Get all talks by this speaker
        List<TalkRecord> talks = talkWritePort.findBySpeakerId(speaker.id());
        
        // Convert talks to summaries with employment check
        List<TalkSummary> talkSummaries = talks.stream()
            .map(talk -> createTalkSummary(talk, speakerCompany, eventDates))
            .filter(Objects::nonNull)
            .sorted(Comparator.comparing(TalkSummary::eventDate).reversed())
            .collect(Collectors.toList());
        
        return new SpeakerWithEmployment(
            speaker.id(),
            speaker.name(),
            speaker.bio(),
            speaker.linkedinUrl(),
            speaker.githubHandle(),
            speakerCompany.jobTitle(),
            speakerCompany.startDate(),
            speakerCompany.endDate(),
            speakerCompany.current() != null && speakerCompany.current(),
            talkSummaries.size(),
            talkSummaries
        );
    }
    
    private TalkSummary createTalkSummary(
            TalkRecord talk, 
            SpeakerCompanyRecord speakerCompany, 
            Map<Long, OffsetDateTime> eventDates) {
        
        // Find the event for this talk
        Long eventId = talkWritePort.findEventIdForTalk(talk.id());
        if (eventId == null) {
            return null;
        }
        
        OffsetDateTime eventDateTime = eventDates.get(eventId);
        if (eventDateTime == null) {
            return null;
        }
        
        LocalDate eventDate = eventDateTime.toLocalDate();
        
        // Check if talk was during employment
        boolean duringEmployment = isDateDuringEmployment(eventDate, speakerCompany);
        
        return new TalkSummary(
            talk.id(),
            talk.title(),
            eventId,
            eventDateTime,
            duringEmployment
        );
    }
    
    private boolean isDateDuringEmployment(LocalDate date, SpeakerCompanyRecord speakerCompany) {
        boolean afterStart = speakerCompany.startDate() == null || 
            !date.isBefore(speakerCompany.startDate());
        boolean beforeEnd = speakerCompany.endDate() == null || 
            !date.isAfter(speakerCompany.endDate());
        
        return afterStart && beforeEnd;
    }
}