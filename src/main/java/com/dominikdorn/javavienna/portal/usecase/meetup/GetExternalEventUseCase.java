package com.dominikdorn.javavienna.portal.usecase.meetup;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;

import java.util.Optional;

/**
 * Use case for fetching a specific external event from Meetup API
 */
public interface GetExternalEventUseCase {
    
    /**
     * Get details of a specific external event from Meetup API
     * @param meetupId The external Meetup event ID
     * @return The event details or empty if not found
     */
    Optional<EventRecord> execute(String meetupId);
}