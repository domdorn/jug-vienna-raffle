package com.dominikdorn.javavienna.portal.port.out;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.domain.model.EventRecordWithRSVPs;

import java.util.List;
import java.util.Optional;

/**
 * Port for accessing external Meetup API
 */
public interface MeetupClientPort {
    
    /**
     * Get all events from Meetup API
     */
    List<EventRecord> getEvents();
    
    /**
     * Get a specific event by Meetup ID
     */
    Optional<EventRecord> getEvent(String meetupId);
    
    /**
     * Get an event with RSVP information
     */
    Optional<EventRecordWithRSVPs> getEventWithRSVPs(String meetupId);
}