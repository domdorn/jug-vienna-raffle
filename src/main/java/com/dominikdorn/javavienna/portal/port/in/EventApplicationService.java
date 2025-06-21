package com.dominikdorn.javavienna.portal.port.in;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;

import java.util.List;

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

}