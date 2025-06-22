package com.dominikdorn.javavienna.portal.usecase.meetup;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;

import java.util.Optional;

/**
 * Use case for fetching external event with RSVPs from Meetup API
 */
public interface GetExternalEventWithRSVPsUseCase {
    
    /**
     * Get detailed event information with RSVPs for the specified Meetup event ID
     * @param meetupId The Meetup event ID
     * @return The event details with RSVPs, or empty if not found
     */
    Optional<EventRecord> execute(String meetupId);
}