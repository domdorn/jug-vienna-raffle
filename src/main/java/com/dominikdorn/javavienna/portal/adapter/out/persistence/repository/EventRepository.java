package com.dominikdorn.javavienna.portal.adapter.out.persistence.repository;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Event;
import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Event entity operations
 */
@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    /**
     * Find all events ordered by creation date (newest first)
     */
    List<Event> findAllByOrderByCreatedAtDesc();

    /**
     * Find all events with a specific status
     */
    List<Event> findByStatusOrderByCreatedAtDesc(EventDraftRecord.EventDraftStatus status);

    /**
     * Find all exported events
     */
    @Query("SELECT e FROM Event e WHERE e.status = 'PUBLISHED' ORDER BY e.startDateTime DESC")
    List<Event> findAllPublished();

    /**
     * Find all unexported events (DRAFT or READY_TO_PUBLISH)
     */
    @Query("SELECT e FROM Event e WHERE e.status IN ('DRAFT', 'READY_TO_PUBLISH') ORDER BY e.updatedAt DESC")
    List<Event> findAllUnpublished();

    /**
     * Find event by Meetup ID
     */
    Optional<Event> findByMeetupId(String meetupId);

    /**
     * Find events with start date after specified time
     */
    List<Event> findByStartDateTimeAfterOrderByStartDateTime(OffsetDateTime afterDateTime);

    /**
     * Find events with start date between specified times
     */
    List<Event> findByStartDateTimeBetweenOrderByStartDateTime(
        OffsetDateTime startDateTime, 
        OffsetDateTime endDateTime
    );

    /**
     * Find events by title containing text (case insensitive)
     */
    @Query("SELECT e FROM Event e WHERE LOWER(e.title) LIKE LOWER(CONCAT('%', :title, '%')) ORDER BY e.updatedAt DESC")
    List<Event> findByTitleContainingIgnoreCase(@Param("title") String title);

    /**
     * Count events by status
     */
    long countByStatus(EventDraftRecord.EventDraftStatus status);

    /**
     * Find upcoming events (start date after now)
     */
    @Query("SELECT e FROM Event e WHERE e.startDateTime > :now ORDER BY e.startDateTime ASC")
    List<Event> findUpcomingEvents(@Param("now") OffsetDateTime now);

    /**
     * Find past events (start date before now)
     */
    @Query("SELECT e FROM Event e WHERE e.startDateTime < :now ORDER BY e.startDateTime DESC")
    List<Event> findPastEvents(@Param("now") OffsetDateTime now);

    /**
     * Find events that are ready to export
     */
    @Query("SELECT e FROM Event e WHERE e.status = 'READY_TO_PUBLISH' ORDER BY e.updatedAt DESC")
    List<Event> findReadyToPublish();

    /**
     * Find events that failed to export
     */
    @Query("SELECT e FROM Event e WHERE e.status = 'PUBLISH_FAILED' ORDER BY e.updatedAt DESC")
    List<Event> findFailedToPublish();

    /**
     * Check if an event exists with the given title and start date (to prevent duplicates)
     */
    boolean existsByTitleAndStartDateTime(String title, OffsetDateTime startDateTime);

    /**
     * Find recently updated events (within last N days)
     */
    @Query("SELECT e FROM Event e WHERE e.updatedAt > :since ORDER BY e.updatedAt DESC")
    List<Event> findRecentlyUpdated(@Param("since") OffsetDateTime since);
    
    /**
     * Find events that are synced from Meetup
     */
    @Query("SELECT e FROM Event e WHERE e.syncStatus = 'SYNCED' ORDER BY e.lastSyncedAt DESC")
    List<Event> findSyncedEvents();
    
    /**
     * Find events with prizes enabled
     */
    List<Event> findByPrizesEnabledTrueOrderByStartDateTimeDesc();
    
    /**
     * Find upcoming events after a specific date/time
     */
    List<Event> findByStartDateTimeAfterOrderByStartDateTimeAsc(OffsetDateTime afterDateTime);
    
    /**
     * Find past events before a specific date/time
     */
    List<Event> findByStartDateTimeBeforeOrderByStartDateTimeDesc(OffsetDateTime beforeDateTime);
}