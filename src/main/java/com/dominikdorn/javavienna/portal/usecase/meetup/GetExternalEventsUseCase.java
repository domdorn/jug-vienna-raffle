package com.dominikdorn.javavienna.portal.usecase.meetup;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;

import java.util.List;

/**
 * Use case for fetching external events from Meetup API
 */
public interface GetExternalEventsUseCase {
    
    /**
     * Fetch a list of available external events from Meetup API
     * @return List of event records representing available external events
     */
    List<EventRecord> execute();
}