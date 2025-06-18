package com.dominikdorn.javavienna.portal.port.out;

import com.dominikdorn.javavienna.portal.common.exception.MeetupApiException;
import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;

/**
 * Port for interacting with the Meetup API
 */
public interface MeetupApiPort {
    
    /**
     * Create a new event on Meetup
     * @param event The event draft to publish
     * @param description The formatted description for Meetup
     * @return The created Meetup event ID
     * @throws MeetupApiException if the API call fails
     */
    String createEvent(EventDraftRecord event, String description) throws MeetupApiException;
    
    /**
     * Update an existing event on Meetup
     * @param meetupEventId The Meetup event ID
     * @param event The updated event draft
     * @param description The formatted description for Meetup
     * @throws MeetupApiException if the API call fails
     */
    void updateEvent(String meetupEventId, EventDraftRecord event, String description) throws MeetupApiException;
    
    /**
     * Get the URL for a Meetup event
     * @param meetupEventId The Meetup event ID
     * @return The URL to the event on Meetup
     */
    String getEventUrl(String meetupEventId);
}