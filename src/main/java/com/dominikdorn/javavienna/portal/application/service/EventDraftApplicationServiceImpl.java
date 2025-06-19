package com.dominikdorn.javavienna.portal.application.service;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.domain.model.VenueRecord;
import com.dominikdorn.javavienna.portal.port.in.EventDraftApplicationService;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.port.out.EventPort;
import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.port.out.VenuePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventDraftApplicationServiceImpl implements EventDraftApplicationService {
    
    private final EventDraftPort eventDraftPort;
    private final EventPort eventPort;
    private final MeetupPort meetupPort;
    private final VenuePort venuePort;
    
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
    @Transactional(readOnly = true)
    public List<VenueRecord> getAllVenues() {
        log.debug("Getting all venues");
        return venuePort.findAll();
    }
    
    @Override
    @Transactional
    public EventDraftRecord importEventFromMeetup(String meetupEventId) {
        log.debug("Importing event from meetup with id: {}", meetupEventId);
        // Import event from Meetup
        EventRecord meetupEvent = meetupPort.getEvent(meetupEventId);
        
        // Convert to EventDraftRecord and save
        EventDraftRecord draft = new EventDraftRecord(
            null,
            meetupEvent.title(),
            meetupEvent.description(),
            meetupEvent.startDateTime(),
            meetupEvent.duration(),
            meetupEvent.venueId(),
            meetupEvent.meetupId(),
            meetupEvent.meetupEventUrl(),
            meetupEvent.status(),
            "DRAFT", // publishStatus
            meetupEvent.rsvpOpenTime(),
            meetupEvent.rsvpCloseTime(),
            meetupEvent.guestLimit(),
            meetupEvent.allowGuests(),
            meetupEvent.selfRsvp(),
            meetupEvent.isPaidEvent(),
            meetupEvent.feeAmount(),
            meetupEvent.feeCurrency(),
            meetupEvent.feeDescription(),
            meetupEvent.howToFindUs(),
            meetupEvent.question(),
            meetupEvent.featuredPhotoId(),
            meetupEvent.latitude(),
            meetupEvent.longitude(),
            meetupEvent.topicsJson(),
            meetupEvent.eventHostsJson(),
            meetupEvent.attributesJson(),
            null, // speakerName
            null, // speakerCompany
            null, // speakerBio
            null, // createdAt
            null, // updatedAt
            LocalDateTime.now(), // lastSyncedAt
            "IMPORTED", // syncStatus
            meetupEvent.token(),
            meetupEvent.prizesEnabled(),
            meetupEvent.raffleExecutedAt(),
            0L    // version
        );
        
        return eventDraftPort.saveEventDraft(draft);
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
            draft.meetupId(),
            draft.meetupEventUrl(),
            draft.status(),
            "PUBLISHED", // publishStatus
            draft.rsvpOpenTime(),
            draft.rsvpCloseTime(),
            draft.guestLimit(),
            draft.allowGuests(),
            draft.selfRsvp(),
            draft.isPaidEvent(),
            draft.feeAmount(),
            draft.feeCurrency(),
            draft.feeDescription(),
            draft.howToFindUs(),
            draft.question(),
            draft.featuredPhotoId(),
            draft.latitude(),
            draft.longitude(),
            draft.topicsJson(),
            draft.eventHostsJson(),
            draft.attributesJson(),
            draft.speakerName(),
            draft.speakerCompany(),
            draft.speakerBio(),
            draft.createdAt(),
            LocalDateTime.now(), // updatedAt
            draft.lastSyncedAt(),
            draft.syncStatus(),
            draft.token(),
            draft.prizesEnabled(),
            draft.raffleExecutedAt(),
            draft.version()
        );
        
        eventDraftPort.saveEventDraft(publishedDraft);
        
        // Convert to EventRecord for return
        return new EventRecord(
            draft.id(),
            draft.title(),
            draft.description(),
            draft.startDateTime(),
            draft.duration(),
            draft.venueId(),
            draft.meetupId(),
            draft.meetupEventUrl(),
            draft.status(),
            draft.rsvpOpenTime(),
            draft.rsvpCloseTime(),
            draft.guestLimit(),
            draft.allowGuests(),
            draft.selfRsvp(),
            draft.isPaidEvent(),
            draft.feeAmount(),
            draft.feeCurrency(),
            draft.feeDescription(),
            draft.howToFindUs(),
            draft.question(),
            draft.featuredPhotoId(),
            draft.latitude(),
            draft.longitude(),
            draft.topicsJson(),
            draft.eventHostsJson(),
            draft.attributesJson(),
            draft.token(),
            draft.prizesEnabled(),
            draft.raffleExecutedAt()
        );
    }
    
    @Override
    @Transactional
    public List<EventDraftRecord> syncEventsFromMeetup(LocalDateTime from, LocalDateTime to) {
        log.debug("Syncing events from meetup between {} and {}", from, to);
        List<EventRecord> meetupEvents = meetupPort.getUpcomingEvents();
        
        // Convert and save as drafts
        return meetupEvents.stream()
            .filter(event -> event.startDateTime() != null)
            .filter(event -> event.startDateTime().isAfter(from) && event.startDateTime().isBefore(to))
            .map(this::convertMeetupEventToDraft)
            .map(eventDraftPort::saveEventDraft)
            .toList();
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
    
    private EventDraftRecord convertMeetupEventToDraft(EventRecord meetupEvent) {
        return new EventDraftRecord(
            null,
            meetupEvent.title(),
            meetupEvent.description(),
            meetupEvent.startDateTime(),
            meetupEvent.duration(),
            meetupEvent.venueId(),
            meetupEvent.meetupId(),
            meetupEvent.meetupEventUrl(),
            meetupEvent.status(),
            "DRAFT", // publishStatus
            meetupEvent.rsvpOpenTime(),
            meetupEvent.rsvpCloseTime(),
            meetupEvent.guestLimit(),
            meetupEvent.allowGuests(),
            meetupEvent.selfRsvp(),
            meetupEvent.isPaidEvent(),
            meetupEvent.feeAmount(),
            meetupEvent.feeCurrency(),
            meetupEvent.feeDescription(),
            meetupEvent.howToFindUs(),
            meetupEvent.question(),
            meetupEvent.featuredPhotoId(),
            meetupEvent.latitude(),
            meetupEvent.longitude(),
            meetupEvent.topicsJson(),
            meetupEvent.eventHostsJson(),
            meetupEvent.attributesJson(),
            null, // speakerName
            null, // speakerCompany
            null, // speakerBio
            null, // createdAt
            null, // updatedAt
            LocalDateTime.now(), // lastSyncedAt
            "IMPORTED", // syncStatus
            meetupEvent.token(),
            meetupEvent.prizesEnabled(),
            meetupEvent.raffleExecutedAt(),
            0L    // version
        );
    }
}