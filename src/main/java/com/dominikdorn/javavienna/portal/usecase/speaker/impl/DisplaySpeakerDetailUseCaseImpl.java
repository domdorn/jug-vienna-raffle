package com.dominikdorn.javavienna.portal.usecase.speaker.impl;

import com.dominikdorn.javavienna.portal.domain.model.*;
import com.dominikdorn.javavienna.portal.port.out.*;
import com.dominikdorn.javavienna.portal.usecase.speaker.DisplaySpeakerDetailUseCase;
import com.dominikdorn.javavienna.portal.usecase.speaker.dto.SpeakerDetailViewData;
import com.dominikdorn.javavienna.portal.usecase.speaker.dto.SpeakerDetailViewData.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DisplaySpeakerDetailUseCaseImpl implements DisplaySpeakerDetailUseCase {
    
    private static final ZoneId VIENNA_ZONE = ZoneId.of("Europe/Vienna");
    
    private final SpeakerPort speakerPort;
    private final TalkPort talkPort;
    private final EventDraftPort eventDraftPort;
    private final CompanyPort companyPort;
    
    @Override
    public SpeakerDetailViewData execute(Long speakerId) {
        // Get speaker
        SpeakerRecord speaker = speakerPort.findById(speakerId)
            .orElseThrow(() -> new IllegalArgumentException("Speaker not found: " + speakerId));
        
        // Get current company
        String currentCompanyName = null;
        String currentJobTitle = null;
        Optional<SpeakerCompanyRecord> currentCompany = companyPort.findCurrentCompanyBySpeakerId(speakerId);
        if (currentCompany.isPresent()) {
            Optional<CompanyRecord> company = companyPort.findById(currentCompany.get().companyId());
            if (company.isPresent()) {
                currentCompanyName = company.get().name();
                currentJobTitle = currentCompany.get().jobTitle();
            }
        }
        
        // Get all talks by this speaker
        List<TalkRecord> talks = talkPort.findBySpeakerIdsContaining(speakerId);
        
        // Get all events for these talks
        Map<Long, Long> talkToEventMap = new HashMap<>();
        Map<Long, EventDraftRecord> eventsById = new HashMap<>();
        
        for (TalkRecord talk : talks) {
            if (talk.id() != null) {
                Long eventId = talkPort.findEventIdForTalk(talk.id());
                if (eventId != null) {
                    talkToEventMap.put(talk.id(), eventId);
                    if (!eventsById.containsKey(eventId)) {
                        eventDraftPort.getEventDraftById(eventId)
                            .ifPresent(event -> eventsById.put(event.id(), event));
                    }
                }
            }
        }
        
        // Transform talks to view data
        List<TalkHistory> talkHistories = talks.stream()
            .filter(talk -> talkToEventMap.containsKey(talk.id()))
            .map(talk -> {
                Long eventId = talkToEventMap.get(talk.id());
                EventDraftRecord event = eventsById.get(eventId);
                
                if (event == null) {
                    return null;
                }
                
                // Get company at event date
                String companyAtEvent = null;
                String jobTitleAtEvent = null;
                
                if (event.startDateTime() != null) {
                    Optional<SpeakerCompanyRecord> companyAtDate = 
                        companyPort.findCompanyBySpeakerIdAndDate(speakerId, event.startDateTime().toLocalDate());
                    
                    if (companyAtDate.isPresent()) {
                        Optional<CompanyRecord> company = companyPort.findById(companyAtDate.get().companyId());
                        if (company.isPresent()) {
                            companyAtEvent = company.get().name();
                            jobTitleAtEvent = companyAtDate.get().jobTitle();
                        }
                    }
                }
                
                // Convert to Vienna time
                ZonedDateTime viennaTime = null;
                if (event.startDateTime() != null) {
                    viennaTime = event.startDateTime().atZoneSameInstant(VIENNA_ZONE);
                }
                
                return new TalkHistory(
                    talk.id(),
                    talk.title(),
                    talk.durationMinutes(),
                    event.id(),
                    event.title(),
                    event.startDateTime(),
                    viennaTime,
                    companyAtEvent,
                    jobTitleAtEvent
                );
            })
            .filter(Objects::nonNull)
            .sorted((t1, t2) -> {
                // Sort by event date, newest first
                if (t1.eventStartDateTime() != null && t2.eventStartDateTime() != null) {
                    return t2.eventStartDateTime().compareTo(t1.eventStartDateTime());
                }
                return 0;
            })
            .toList();
        
        // Get career history
        List<SpeakerCompanyRecord> companyHistory = companyPort.findSpeakerCompaniesBySpeakerId(speakerId);
        
        // Get all company records
        Map<Long, CompanyRecord> companiesById = new HashMap<>();
        for (SpeakerCompanyRecord sc : companyHistory) {
            if (!companiesById.containsKey(sc.companyId())) {
                companyPort.findById(sc.companyId())
                    .ifPresent(c -> companiesById.put(c.id(), c));
            }
        }
        
        // Transform to career history
        List<CareerHistory> careerHistories = companyHistory.stream()
            .map(sc -> {
                CompanyRecord company = companiesById.get(sc.companyId());
                if (company == null) {
                    return null;
                }
                
                return new CareerHistory(
                    company.id(),
                    company.name(),
                    sc.jobTitle(),
                    sc.startDate(),
                    sc.endDate(),
                    Boolean.TRUE.equals(sc.current()),
                    null  // Will be calculated by getPeriodDisplay()
                );
            })
            .filter(Objects::nonNull)
            .sorted((c1, c2) -> {
                // Sort by start date, newest first
                if (c1.startDate() != null && c2.startDate() != null) {
                    return c2.startDate().compareTo(c1.startDate());
                }
                return 0;
            })
            .toList();
        
        // Check if has social links
        boolean hasSocialLinks = (speaker.linkedinUrl() != null && !speaker.linkedinUrl().isEmpty()) ||
            (speaker.twitterHandle() != null && !speaker.twitterHandle().isEmpty()) ||
            (speaker.githubHandle() != null && !speaker.githubHandle().isEmpty()) ||
            (speaker.websiteUrl() != null && !speaker.websiteUrl().isEmpty());
        
        return new SpeakerDetailViewData(
            speaker.id(),
            speaker.name(),
            speaker.bio(),
            speaker.profilePicUrl(),
            speaker.profileImageUuid(),
            currentCompanyName,
            currentJobTitle,
            speaker.linkedinUrl(),
            speaker.twitterHandle(),
            speaker.githubHandle(),
            speaker.websiteUrl(),
            talkHistories,
            careerHistories,
            (speaker.profileImageUuid() != null) || (speaker.profilePicUrl() != null && !speaker.profilePicUrl().isEmpty()),
            hasSocialLinks
        );
    }
}