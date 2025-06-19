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
    
    /**
     * Get current user information
     */
    String getCurrentUser();
    
    /**
     * Get current user in group context
     */
    String getCurrentUserInGroup();
    
    /**
     * Get current user's groups
     */
    String getCurrentUserGroups();
    
    /**
     * Execute legacy query
     */
    String executeLegacyQuery(String query);
    
    /**
     * Execute new query
     */
    String executeNewQuery(String query);
}