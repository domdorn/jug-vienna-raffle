package com.vaadin.demo.application.application.port.out;

import com.vaadin.demo.application.domain.model.EventDraftRecord;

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
    
    /**
     * Exception thrown when Meetup API operations fail
     */
    class MeetupApiException extends Exception {
        public MeetupApiException(String message) {
            super(message);
        }
        
        public MeetupApiException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}