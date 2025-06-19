package com.dominikdorn.javavienna.portal.port.in;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.domain.model.VenueRecord;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Application service for managing event drafts.
 * This service handles all operations related to event drafts in the admin interface.
 */
public interface EventDraftApplicationService {
    
    /**
     * Get all event drafts
     */
    List<EventDraftRecord> getAllEventDrafts();
    
    /**
     * Get an event draft by ID
     */
    Optional<EventDraftRecord> getEventDraftById(Long id);
    
    /**
     * Get an event draft by Meetup event ID
     */
    Optional<EventDraftRecord> getEventDraftByMeetupEventId(String meetupEventId);
    
    /**
     * Save an event draft
     */
    EventDraftRecord saveEventDraft(EventDraftRecord eventDraft);
    
    /**
     * Delete an event draft
     */
    void deleteEventDraft(Long id);
    
    /**
     * Get all venues
     */
    List<VenueRecord> getAllVenues();
    
    /**
     * Import an event from Meetup
     */
    EventDraftRecord importEventFromMeetup(String meetupEventId);
    
    /**
     * Publish an event draft
     */
    EventRecord publishEventDraft(Long eventDraftId);
    
    /**
     * Sync events from Meetup
     */
    List<EventDraftRecord> syncEventsFromMeetup(LocalDateTime from, LocalDateTime to);
    
    /**
     * Update event with talks and speakers
     */
    EventDraftRecord updateEventWithTalksAndSpeakers(Long eventId, List<Long> talkIds);
}