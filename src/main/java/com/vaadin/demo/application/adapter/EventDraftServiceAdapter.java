package com.vaadin.demo.application.adapter;

import com.vaadin.demo.application.adapter.out.persistence.repository.EventDraftRepository;
import com.vaadin.demo.application.application.port.out.EventDraftPort;
import com.vaadin.demo.application.domain.model.EventDraftRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Adapter implementation of the EventDraftPort interface
 * This service handles all EventDraft-related database operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EventDraftServiceAdapter implements EventDraftPort {

    private final EventDraftRepository eventDraftRepository;

    @Override
    @Transactional(readOnly = true)
    public Optional<EventDraftRecord> getEventDraftById(Long id) {
        return eventDraftRepository.findById(id)
                .map(Mapper::toEventDraftRecord);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventDraftRecord> getAllEventDrafts() {
        return eventDraftRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(Mapper::toEventDraftRecord)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventDraftRecord> getEventDraftsByStatus(EventDraftRecord.EventDraftStatus status) {
        return eventDraftRepository.findByStatusOrderByCreatedAtDesc(status).stream()
                .map(Mapper::toEventDraftRecord)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventDraftRecord> getPublishedEventDrafts() {
        return eventDraftRepository.findAllPublished().stream()
                .map(Mapper::toEventDraftRecord)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventDraftRecord> getUnpublishedEventDrafts() {
        return eventDraftRepository.findAllUnpublished().stream()
                .map(Mapper::toEventDraftRecord)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EventDraftRecord> getEventDraftByMeetupEventId(String meetupEventId) {
        return eventDraftRepository.findByMeetupEventId(meetupEventId)
                .map(Mapper::toEventDraftRecord);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventDraftRecord> getUpcomingEvents() {
        OffsetDateTime now = OffsetDateTime.now();
        return eventDraftRepository.findUpcomingEvents(now).stream()
                .map(Mapper::toEventDraftRecord)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventDraftRecord> getPastEvents() {
        OffsetDateTime now = OffsetDateTime.now();
        return eventDraftRepository.findPastEvents(now).stream()
                .map(Mapper::toEventDraftRecord)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventDraftRecord> getReadyToPublish() {
        return eventDraftRepository.findReadyToPublish().stream()
                .map(Mapper::toEventDraftRecord)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventDraftRecord> getFailedToPublish() {
        return eventDraftRepository.findFailedToPublish().stream()
                .map(Mapper::toEventDraftRecord)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventDraftRecord> searchEventDraftsByTitle(String title) {
        return eventDraftRepository.findByTitleContainingIgnoreCase(title).stream()
                .map(Mapper::toEventDraftRecord)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventDraftRecord> getEventDraftsBetween(OffsetDateTime start, OffsetDateTime end) {
        return eventDraftRepository.findByStartDateTimeBetweenOrderByStartDateTime(start, end).stream()
                .map(Mapper::toEventDraftRecord)
                .toList();
    }

    @Override
    @Transactional
    public EventDraftRecord saveEventDraft(EventDraftRecord eventDraft) {
        log.info("Saving event draft: {}", eventDraft.title());
        
        var entity = Mapper.toEventDraftEntity(eventDraft);
        var savedEntity = eventDraftRepository.save(entity);
        
        log.info("Successfully saved event draft with ID: {}", savedEntity.getId());
        return Mapper.toEventDraftRecord(savedEntity);
    }

    @Override
    @Transactional
    public void deleteEventDraft(Long id) {
        log.info("Deleting event draft with ID: {}", id);
        
        if (!eventDraftRepository.existsById(id)) {
            throw new IllegalArgumentException("Event draft not found: " + id);
        }
        
        eventDraftRepository.deleteById(id);
        log.info("Successfully deleted event draft with ID: {}", id);
    }

    @Override
    @Transactional
    public EventDraftRecord markReadyToPublish(Long id) {
        log.info("Marking event draft {} as ready to publish", id);
        
        var entity = eventDraftRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Event draft not found: " + id));
                
        entity.markReadyToPublish();
        var savedEntity = eventDraftRepository.save(entity);
        
        log.info("Successfully marked event draft {} as ready to publish", id);
        return Mapper.toEventDraftRecord(savedEntity);
    }

    @Override
    @Transactional
    public EventDraftRecord markAsPublished(Long id, String meetupEventId, String meetupEventUrl) {
        log.info("Marking event draft {} as published with Meetup ID: {}", id, meetupEventId);
        
        var entity = eventDraftRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Event draft not found: " + id));
                
        entity.markAsPublished(meetupEventId, meetupEventUrl);
        var savedEntity = eventDraftRepository.save(entity);
        
        log.info("Successfully marked event draft {} as published", id);
        return Mapper.toEventDraftRecord(savedEntity);
    }

    @Override
    @Transactional
    public EventDraftRecord markPublishFailed(Long id) {
        log.info("Marking event draft {} as failed to publish", id);
        
        var entity = eventDraftRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Event draft not found: " + id));
                
        entity.markPublishFailed();
        var savedEntity = eventDraftRepository.save(entity);
        
        log.info("Successfully marked event draft {} as failed to publish", id);
        return Mapper.toEventDraftRecord(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByTitleAndStartDateTime(String title, OffsetDateTime startDateTime) {
        return eventDraftRepository.existsByTitleAndStartDateTime(title, startDateTime);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatus(EventDraftRecord.EventDraftStatus status) {
        return eventDraftRepository.countByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventDraftRecord> getRecentlyUpdated(int days) {
        OffsetDateTime since = OffsetDateTime.now().minusDays(days);
        return eventDraftRepository.findRecentlyUpdated(since).stream()
                .map(Mapper::toEventDraftRecord)
                .toList();
    }
}