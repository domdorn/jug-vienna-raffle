package com.dominikdorn.javavienna.portal.port.out;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Port for EventDraft operations in the hexagonal architecture
 */
public interface EventDraftPort {

    /**
     * Get an event draft by ID
     */
    Optional<EventDraftRecord> getEventDraftById(Long id);
    
    /**
     * Find an event draft by ID (alias for getEventDraftById)
     */
    default Optional<EventDraftRecord> findById(Long id) {
        return getEventDraftById(id);
    }

    /**
     * Get all event drafts ordered by creation date (newest first)
     */
    List<EventDraftRecord> getAllEventDrafts();

    /**
     * Get event drafts by status
     */
    List<EventDraftRecord> getEventDraftsByStatus(EventDraftRecord.EventDraftStatus status);

    /**
     * Get all published event drafts
     */
    List<EventDraftRecord> getPublishedEventDrafts();

    /**
     * Get all unpublished drafts (DRAFT or READY_TO_PUBLISH)
     */
    List<EventDraftRecord> getUnpublishedEventDrafts();

    /**
     * Get event draft by Meetup event ID
     */
    Optional<EventDraftRecord> getEventDraftByMeetupEventId(String meetupEventId);

    /**
     * Get upcoming events (start date after now)
     */
    List<EventDraftRecord> getUpcomingEvents();

    /**
     * Get past events (start date before now)
     */
    List<EventDraftRecord> getPastEvents();

    /**
     * Get drafts that are ready to publish
     */
    List<EventDraftRecord> getReadyToPublish();

    /**
     * Get drafts that failed to publish
     */
    List<EventDraftRecord> getFailedToPublish();

    /**
     * Search event drafts by title
     */
    List<EventDraftRecord> searchEventDraftsByTitle(String title);

    /**
     * Get events within a date range
     */
    List<EventDraftRecord> getEventDraftsBetween(OffsetDateTime start, OffsetDateTime end);

    /**
     * Save an event draft (create or update)
     */
    EventDraftRecord saveEventDraft(EventDraftRecord eventDraft);

    /**
     * Delete an event draft
     */
    void deleteEventDraft(Long id);

    /**
     * Mark event draft as ready to publish
     */
    EventDraftRecord markReadyToPublish(Long id);

    /**
     * Mark event draft as published with Meetup information
     */
    EventDraftRecord markAsPublished(Long id, String meetupEventId, String meetupEventUrl);

    /**
     * Mark event draft as failed to publish
     */
    EventDraftRecord markPublishFailed(Long id);

    /**
     * Check if an event draft exists with the given title and start date
     */
    boolean existsByTitleAndStartDateTime(String title, OffsetDateTime startDateTime);

    /**
     * Count drafts by status
     */
    long countByStatus(EventDraftRecord.EventDraftStatus status);

    /**
     * Get recently updated drafts (within last N days)
     */
    List<EventDraftRecord> getRecentlyUpdated(int days);
}