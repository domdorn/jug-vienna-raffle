package com.dominikdorn.javavienna.portal.port.in;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;

import java.util.List;
import java.util.Optional;
import java.util.Map;

/**
 * Application service for event-related operations.
 * This service provides a unified interface for working with events,
 * whether they are imported from Meetup or created locally.
 */
public interface EventApplicationService {
    
    /**
     * Get all events sorted by date (newest first)
     */
    List<EventDraftRecord> getAllEventsSortedByDate();
    
    /**
     * Get an event by its ID with all related data
     */
    Optional<EventWithDetails> getEventWithDetails(Long eventId);
    
    /**
     * Get talks for multiple events efficiently
     */
    Map<Long, List<TalkRecord>> getTalksForEvents(List<Long> eventIds);
    
    /**
     * Get speakers for a list of speaker IDs
     */
    List<SpeakerRecord> getSpeakersByIds(List<Long> speakerIds);
    
    /**
     * Record class containing event with all its details
     */
    record EventWithDetails(
        EventDraftRecord event,
        List<TalkRecord> talks,
        Map<Long, SpeakerRecord> speakersById
    ) {}
}