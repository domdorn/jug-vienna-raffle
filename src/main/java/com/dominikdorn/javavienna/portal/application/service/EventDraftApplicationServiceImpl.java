package com.dominikdorn.javavienna.portal.application.service;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.port.in.EventDraftApplicationService;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventDraftApplicationServiceImpl implements EventDraftApplicationService {
    
    private final EventDraftPort eventDraftPort;
    
    @Override
    @Transactional(readOnly = true)
    public List<EventDraftRecord> getAllEventDrafts() {
        log.debug("Getting all event drafts");
        return eventDraftPort.getAllEventDrafts();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<EventDraftRecord> getEventDraftById(Long id) {
        log.debug("Getting event draft by id: {}", id);
        return eventDraftPort.getEventDraftById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<EventDraftRecord> getEventDraftByMeetupEventId(String meetupEventId) {
        log.debug("Getting event draft by meetup event id: {}", meetupEventId);
        return eventDraftPort.getEventDraftByMeetupEventId(meetupEventId);
    }
    
    @Override
    @Transactional
    public EventDraftRecord saveEventDraft(EventDraftRecord eventDraft) {
        log.debug("Saving event draft: {}", eventDraft.title());
        return eventDraftPort.saveEventDraft(eventDraft);
    }
    
    @Override
    @Transactional
    public void deleteEventDraft(Long id) {
        log.debug("Deleting event draft with id: {}", id);
        eventDraftPort.deleteEventDraft(id);
    }
    
    @Override
    @Transactional
    public EventDraftRecord importEventFromMeetup(String meetupEventId) {
        log.debug("Importing event from meetup with id: {}", meetupEventId);
        // This should be implemented properly with Meetup API
        throw new UnsupportedOperationException("Import from Meetup not implemented yet");
    }
    
    @Override
    @Transactional
    public EventRecord publishEventDraft(Long eventDraftId) {
        log.debug("Publishing event draft with id: {}", eventDraftId);
        EventDraftRecord draft = eventDraftPort.getEventDraftById(eventDraftId)
            .orElseThrow(() -> new IllegalArgumentException("Event draft not found: " + eventDraftId));
        
        // Update publish status
        EventDraftRecord publishedDraft = new EventDraftRecord(
            draft.id(),
            draft.title(),
            draft.description(),
            draft.startDateTime(),
            draft.duration(),
            draft.venueId(),
            draft.howToFindUs(),
            draft.latitude(),
            draft.longitude(),
            draft.status(),
            "PUBLISHED", // publishStatus
            draft.question(),
            draft.selfRsvp(),
            draft.featuredPhotoId(),
            draft.eventHosts(),
            draft.topics(),
            draft.attributes(),
            draft.speakerName(),
            draft.speakerBio(),
            draft.speakerCompany(),
            draft.isPaidEvent(),
            draft.feeAmount(),
            draft.feeCurrency(),
            draft.feeDescription(),
            draft.rsvpOpenTime(),
            draft.rsvpCloseTime(),
            draft.guestLimit(),
            draft.allowGuests(),
            draft.createdAt(),
            OffsetDateTime.now(), // updatedAt
            draft.meetupEventId(),
            draft.meetupEventUrl(),
            draft.meetupId(),
            draft.syncStatus(),
            draft.lastSyncedAt(),
            draft.token(),
            draft.prizesEnabled(),
            draft.raffleExecutedAt(),
            draft.prizes(),
            draft.talks(),
            draft.participants()
        );
        
        eventDraftPort.saveEventDraft(publishedDraft);
        
        // Convert to simple EventRecord for return
        return EventRecord.simple(
            draft.id(),
            draft.meetupId(),
            draft.title()
        );
    }
    
    @Override
    @Transactional
    public List<EventDraftRecord> syncEventsFromMeetup(LocalDateTime from, LocalDateTime to) {
        log.debug("Syncing events from meetup between {} and {}", from, to);
        // This should be implemented properly with Meetup API
        throw new UnsupportedOperationException("Sync from Meetup not implemented yet");
    }
    
    @Override
    @Transactional
    public EventDraftRecord updateEventWithTalksAndSpeakers(Long eventId, List<Long> talkIds) {
        log.debug("Updating event {} with talks: {}", eventId, talkIds);
        EventDraftRecord draft = eventDraftPort.getEventDraftById(eventId)
            .orElseThrow(() -> new IllegalArgumentException("Event draft not found: " + eventId));
        
        // The talks are already associated with the event through the Talk entity
        // We just need to return the updated draft
        return draft;
    }
    
    @Override
    @Transactional
    public EventDraftRecord markReadyToPublish(Long id) {
        log.debug("Marking event draft {} as ready to publish", id);
        return eventDraftPort.markReadyToPublish(id);
    }
    
}