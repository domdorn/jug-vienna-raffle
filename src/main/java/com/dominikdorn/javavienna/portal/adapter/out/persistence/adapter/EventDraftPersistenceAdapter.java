package com.dominikdorn.javavienna.portal.adapter.out.persistence.adapter;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Event;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.EventRepository;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.mapper.EntityToDomainMapper;
import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service implementation of the EventDraftPort interface
 * This service handles all EventDraft-related business logic
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class EventDraftPersistenceAdapter implements EventDraftPort {

    private final EventRepository eventRepository;
    private final EntityToDomainMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public Optional<EventDraftRecord> getEventDraftById(Long id) {
        return eventRepository.findById(id)
                .map(mapper::toEventDraftRecord);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventDraftRecord> getAllEventDrafts() {
        return eventRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(mapper::toEventDraftRecord)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventDraftRecord> getEventDraftsByStatus(EventDraftRecord.EventDraftStatus status) {
        return eventRepository.findByStatusOrderByCreatedAtDesc(status).stream()
                .map(mapper::toEventDraftRecord)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventDraftRecord> getPublishedEventDrafts() {
        return eventRepository.findAllPublished().stream()
                .map(mapper::toEventDraftRecord)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventDraftRecord> getUnpublishedEventDrafts() {
        return eventRepository.findAllUnpublished().stream()
                .map(mapper::toEventDraftRecord)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EventDraftRecord> getEventDraftByMeetupEventId(String meetupEventId) {
        return eventRepository.findByMeetupId(meetupEventId)
                .map(mapper::toEventDraftRecord);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventDraftRecord> getUpcomingEvents() {
        OffsetDateTime now = OffsetDateTime.now();
        return eventRepository.findUpcomingEvents(now).stream()
                .map(mapper::toEventDraftRecord)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventDraftRecord> getPastEvents() {
        OffsetDateTime now = OffsetDateTime.now();
        return eventRepository.findPastEvents(now).stream()
                .map(mapper::toEventDraftRecord)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventDraftRecord> getReadyToPublish() {
        return eventRepository.findReadyToPublish().stream()
                .map(mapper::toEventDraftRecord)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventDraftRecord> getFailedToPublish() {
        return eventRepository.findFailedToPublish().stream()
                .map(mapper::toEventDraftRecord)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventDraftRecord> searchEventDraftsByTitle(String title) {
        return eventRepository.findByTitleContainingIgnoreCase(title).stream()
                .map(mapper::toEventDraftRecord)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventDraftRecord> getEventDraftsBetween(OffsetDateTime start, OffsetDateTime end) {
        return eventRepository.findByStartDateTimeBetweenOrderByStartDateTime(start, end).stream()
                .map(mapper::toEventDraftRecord)
                .toList();
    }

    @Override
    @Transactional
    public EventDraftRecord saveEventDraft(EventDraftRecord eventDraft) {
        log.info("Saving event draft: {}", eventDraft.title());
        
        Event entity;
        if (eventDraft.id() != null) {
            // For existing events, fetch from database to preserve relationships
            entity = eventRepository.findById(eventDraft.id())
                .orElseThrow(() -> new IllegalArgumentException("Event not found with id: " + eventDraft.id()));
            // Update only the fields, not the relationships
            mapper.updateEventEntity(entity, eventDraft);
        } else {
            // For new events, create a new entity
            entity = mapper.toEventEntity(eventDraft);
        }
        
        var savedEntity = eventRepository.save(entity);
        
        log.info("Successfully saved event draft with ID: {}", savedEntity.getId());
        return mapper.toEventDraftRecord(savedEntity);
    }

    @Override
    @Transactional
    public void deleteEventDraft(Long id) {
        log.info("Deleting event draft with ID: {}", id);
        
        if (!eventRepository.existsById(id)) {
            throw new IllegalArgumentException("Event draft not found: " + id);
        }
        
        eventRepository.deleteById(id);
        log.info("Successfully deleted event draft with ID: {}", id);
    }

    @Override
    @Transactional
    public EventDraftRecord markReadyToPublish(Long id) {
        log.info("Marking event draft {} as ready to publish", id);
        
        var entity = eventRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Event draft not found: " + id));
                
        entity.markReadyToExport();
        var savedEntity = eventRepository.save(entity);
        
        log.info("Successfully marked event draft {} as ready to publish", id);
        return mapper.toEventDraftRecord(savedEntity);
    }

    @Override
    @Transactional
    public EventDraftRecord markAsPublished(Long id, String meetupEventId, String meetupEventUrl) {
        log.info("Marking event draft {} as published with Meetup ID: {}", id, meetupEventId);
        
        var entity = eventRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Event draft not found: " + id));
                
        entity.markAsExported(meetupEventId, meetupEventUrl);
        var savedEntity = eventRepository.save(entity);
        
        log.info("Successfully marked event draft {} as published", id);
        return mapper.toEventDraftRecord(savedEntity);
    }

    @Override
    @Transactional
    public EventDraftRecord markPublishFailed(Long id) {
        log.info("Marking event draft {} as failed to publish", id);
        
        var entity = eventRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Event draft not found: " + id));
                
        entity.markExportFailed();
        var savedEntity = eventRepository.save(entity);
        
        log.info("Successfully marked event draft {} as failed to publish", id);
        return mapper.toEventDraftRecord(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByTitleAndStartDateTime(String title, OffsetDateTime startDateTime) {
        return eventRepository.existsByTitleAndStartDateTime(title, startDateTime);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatus(EventDraftRecord.EventDraftStatus status) {
        return eventRepository.countByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventDraftRecord> getRecentlyUpdated(int days) {
        OffsetDateTime since = OffsetDateTime.now().minusDays(days);
        return eventRepository.findRecentlyUpdated(since).stream()
                .map(mapper::toEventDraftRecord)
                .toList();
    }
}