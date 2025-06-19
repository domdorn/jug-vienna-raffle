package com.dominikdorn.javavienna.portal.application.service;

import com.dominikdorn.javavienna.portal.port.in.EventApplicationService;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.port.out.TalkPort;
import com.dominikdorn.javavienna.portal.port.out.SpeakerPort;
import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventApplicationServiceImpl implements EventApplicationService {
    
    private final EventDraftPort eventDraftPort;
    private final TalkPort talkPort;
    private final SpeakerPort speakerPort;
    
    @Override
    @Transactional(readOnly = true)
    public List<EventDraftRecord> getAllEventsSortedByDate() {
        log.debug("Getting all events sorted by date");
        // Get all events from the database
        List<EventDraftRecord> allEvents = eventDraftPort.getAllEventDrafts();
        
        // Filter and sort
        return allEvents.stream()
            .filter(event -> event.startDateTime() != null)
            .sorted((a, b) -> b.startDateTime().compareTo(a.startDateTime())) // Newest first
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<EventWithDetails> getEventWithDetails(Long eventId) {
        log.debug("Getting event with details for id: {}", eventId);
        
        return eventDraftPort.getEventDraftById(eventId)
            .map(event -> {
                // Get talks for this event
                List<TalkRecord> talks = talkPort.findByEventId(eventId);
                
                // Get all speaker IDs from talks
                List<Long> speakerIds = talks.stream()
                    .flatMap(talk -> talk.speakerIds().stream())
                    .distinct()
                    .collect(Collectors.toList());
                
                // Get speakers
                Map<Long, SpeakerRecord> speakersById = speakerPort.findByIds(speakerIds).stream()
                    .collect(Collectors.toMap(SpeakerRecord::id, speaker -> speaker));
                
                return new EventWithDetails(event, talks, speakersById);
            });
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<Long, List<TalkRecord>> getTalksForEvents(List<Long> eventIds) {
        log.debug("Getting talks for {} events", eventIds.size());
        
        Map<Long, List<TalkRecord>> talksByEventId = new HashMap<>();
        for (Long eventId : eventIds) {
            if (eventId != null) {
                talksByEventId.put(eventId, talkPort.findByEventId(eventId));
            }
        }
        return talksByEventId;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SpeakerRecord> getSpeakersByIds(List<Long> speakerIds) {
        log.debug("Getting speakers by ids: {}", speakerIds);
        if (speakerIds == null || speakerIds.isEmpty()) {
            return List.of();
        }
        return speakerPort.findByIds(speakerIds);
    }
}