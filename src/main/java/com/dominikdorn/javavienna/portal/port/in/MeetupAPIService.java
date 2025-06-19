package com.dominikdorn.javavienna.portal.port.in;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;

import java.util.List;
import java.util.Optional;

/**
 * Application service interface for fetching external Meetup data
 * This is separate from MeetupApplicationService, which focuses on domain operations
 */
public interface MeetupAPIService {

    /**
     * Fetch a list of available external events from Meetup API
     * @return List of event records representing available external events
     */
    List<EventRecord> getExternalEvents();

    /**
     * Get details of a specific external event from Meetup API
     * @param meetupId The external Meetup event ID
     * @return The event details or empty if not found
     */
    Optional<EventRecord> getExternalEvent(String meetupId);

    /**
     * Get detailed event information with RSVPs for the specified Meetup event ID
     * @param meetupId The Meetup event ID
     * @return The event details with RSVPs, or empty if not found
     */
    Optional<EventRecord> getExternalEventWithRSVPs(String meetupId);
    
    /**
     * Get current user information from Meetup API
     * @return User information as a string (for sample view)
     */
    String getCurrentUser();
    
    /**
     * Get current user information in group context
     * @return User in group information as a string (for sample view)
     */
    String getCurrentUserInGroup();
    
    /**
     * Get groups for current user
     * @return Groups information as a string (for sample view)
     */
    String getCurrentUserGroups();
    
    /**
     * Execute a legacy query against Meetup API
     * @param query The query string
     * @return Query result as a string (for sample view)
     */
    String executeLegacyQuery(String query);
    
    /**
     * Execute a new query against Meetup API
     * @param query The query string
     * @return Query result as a string (for sample view)
     */
    String executeNewQuery(String query);
}