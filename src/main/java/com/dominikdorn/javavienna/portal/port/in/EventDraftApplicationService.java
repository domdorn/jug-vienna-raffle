package com.dominikdorn.javavienna.portal.port.in;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;

import java.util.Optional;

/**
 * Application service for managing event drafts.
 * This service handles all operations related to event drafts in the admin interface.
 */
public interface EventDraftApplicationService {

    /**
     * Get an event draft by ID
     */
    Optional<EventDraftRecord> getEventDraftById(Long id);

    /**
     * Save an event draft
     */
    EventDraftRecord saveEventDraft(EventDraftRecord eventDraft);

}