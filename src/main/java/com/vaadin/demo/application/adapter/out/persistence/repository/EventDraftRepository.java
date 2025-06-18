package com.vaadin.demo.application.adapter.out.persistence.repository;

import com.vaadin.demo.application.adapter.out.persistence.data.EventDraft;
import com.vaadin.demo.application.domain.model.EventDraftRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for EventDraft entity operations
 */
@Repository
public interface EventDraftRepository extends JpaRepository<EventDraft, Long> {

    /**
     * Find all event drafts ordered by creation date (newest first)
     */
    List<EventDraft> findAllByOrderByCreatedAtDesc();

    /**
     * Find all event drafts with a specific status
     */
    List<EventDraft> findByStatusOrderByCreatedAtDesc(EventDraftRecord.EventDraftStatus status);

    /**
     * Find all published event drafts
     */
    @Query("SELECT ed FROM EventDraft ed WHERE ed.status = 'PUBLISHED' ORDER BY ed.startDateTime DESC")
    List<EventDraft> findAllPublished();

    /**
     * Find all unpublished drafts (DRAFT or READY_TO_PUBLISH)
     */
    @Query("SELECT ed FROM EventDraft ed WHERE ed.status IN ('DRAFT', 'READY_TO_PUBLISH') ORDER BY ed.updatedAt DESC")
    List<EventDraft> findAllUnpublished();

    /**
     * Find event draft by Meetup event ID
     */
    Optional<EventDraft> findByMeetupEventId(String meetupEventId);

    /**
     * Find event drafts with start date after specified time
     */
    List<EventDraft> findByStartDateTimeAfterOrderByStartDateTime(OffsetDateTime afterDateTime);

    /**
     * Find event drafts with start date between specified times
     */
    List<EventDraft> findByStartDateTimeBetweenOrderByStartDateTime(
        OffsetDateTime startDateTime, 
        OffsetDateTime endDateTime
    );

    /**
     * Find event drafts by title containing text (case insensitive)
     */
    @Query("SELECT ed FROM EventDraft ed WHERE LOWER(ed.title) LIKE LOWER(CONCAT('%', :title, '%')) ORDER BY ed.updatedAt DESC")
    List<EventDraft> findByTitleContainingIgnoreCase(@Param("title") String title);

    /**
     * Count drafts by status
     */
    long countByStatus(EventDraftRecord.EventDraftStatus status);

    /**
     * Find upcoming events (start date after now)
     */
    @Query("SELECT ed FROM EventDraft ed WHERE ed.startDateTime > :now ORDER BY ed.startDateTime ASC")
    List<EventDraft> findUpcomingEvents(@Param("now") OffsetDateTime now);

    /**
     * Find past events (start date before now)
     */
    @Query("SELECT ed FROM EventDraft ed WHERE ed.startDateTime < :now ORDER BY ed.startDateTime DESC")
    List<EventDraft> findPastEvents(@Param("now") OffsetDateTime now);

    /**
     * Find drafts that are ready to publish
     */
    @Query("SELECT ed FROM EventDraft ed WHERE ed.status = 'READY_TO_PUBLISH' ORDER BY ed.updatedAt DESC")
    List<EventDraft> findReadyToPublish();

    /**
     * Find drafts that failed to publish
     */
    @Query("SELECT ed FROM EventDraft ed WHERE ed.status = 'PUBLISH_FAILED' ORDER BY ed.updatedAt DESC")
    List<EventDraft> findFailedToPublish();

    /**
     * Check if an event draft exists with the given title and start date (to prevent duplicates)
     */
    boolean existsByTitleAndStartDateTime(String title, OffsetDateTime startDateTime);

    /**
     * Find recently updated drafts (within last N days)
     */
    @Query("SELECT ed FROM EventDraft ed WHERE ed.updatedAt > :since ORDER BY ed.updatedAt DESC")
    List<EventDraft> findRecentlyUpdated(@Param("since") OffsetDateTime since);
}