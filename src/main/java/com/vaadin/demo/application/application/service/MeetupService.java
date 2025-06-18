package com.vaadin.demo.application.application.service;

import com.vaadin.demo.application.application.port.out.EventDraftPort;
import com.vaadin.demo.application.application.port.out.MeetupApiPort;
import com.vaadin.demo.application.application.port.out.MeetupApiPort.MeetupApiException;
import com.vaadin.demo.application.application.port.out.SpeakerPort;
import com.vaadin.demo.application.application.port.out.TalkPort;
import com.vaadin.demo.application.domain.model.EventDraftRecord;
import com.vaadin.demo.application.domain.model.SpeakerRecord;
import com.vaadin.demo.application.domain.model.TalkRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for managing the integration between local events and Meetup
 */
@Service
@Transactional
public class MeetupService {
    
    private static final Logger logger = LoggerFactory.getLogger(MeetupService.class);
    
    private final EventDraftPort eventDraftPort;
    private final TalkPort talkPort;
    private final SpeakerPort speakerPort;
    private final MeetupApiPort meetupApiPort;
    private final MeetupDescriptionGenerator descriptionGenerator;
    
    public MeetupService(EventDraftPort eventDraftPort, TalkPort talkPort, SpeakerPort speakerPort,
                        MeetupApiPort meetupApiPort, MeetupDescriptionGenerator descriptionGenerator) {
        this.eventDraftPort = eventDraftPort;
        this.talkPort = talkPort;
        this.speakerPort = speakerPort;
        this.meetupApiPort = meetupApiPort;
        this.descriptionGenerator = descriptionGenerator;
    }
    
    /**
     * Publish an event draft to Meetup
     * @param eventId The ID of the event draft to publish
     * @throws IllegalStateException if the event is not ready to publish
     * @throws MeetupApiException if the API call fails
     */
    public void publishToMeetup(Long eventId) throws MeetupApiException {
        EventDraftRecord event = eventDraftPort.findById(eventId)
            .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));
            
        if (event.status() != EventDraftRecord.EventDraftStatus.READY_TO_PUBLISH &&
            event.status() != EventDraftRecord.EventDraftStatus.PUBLISH_FAILED) {
            throw new IllegalStateException("Event is not ready to publish. Current status: " + event.status());
        }
        
        // Validate required fields
        validateEventForPublishing(event);
        
        String meetupEventId = null;
        String meetupEventUrl = null;
        
        try {
            // Generate description
            String description = generateDescription(event);
            
            // Create event on Meetup as DRAFT
            meetupEventId = meetupApiPort.createEvent(event, description);
            meetupEventUrl = meetupApiPort.getEventUrl(meetupEventId);
            
        } catch (Exception e) {
            // Mark as failed only if Meetup API call failed
            markEventAsFailed(event);
            logger.error("Failed to create event on Meetup", e);
            throw new MeetupApiException("Failed to create event on Meetup: " + e.getMessage(), e);
        }
        
        // If we get here, the Meetup event was created successfully
        try {
            // Refresh the event from database to get the latest version
            EventDraftRecord currentEvent = eventDraftPort.findById(eventId)
                .orElseThrow(() -> new IllegalStateException("Event not found after Meetup creation: " + eventId));
            
            // Update local event with Meetup information
            EventDraftRecord publishedEvent = new EventDraftRecord(
                currentEvent.id(),
                currentEvent.title(),
                currentEvent.description(),
                currentEvent.startDateTime(),
                currentEvent.duration(),
                currentEvent.venueId(),
                currentEvent.howToFindUs(),
                currentEvent.latitude(),
                currentEvent.longitude(),
                EventDraftRecord.EventDraftStatus.PUBLISHED,
                "DRAFT",
                currentEvent.question(),
                currentEvent.selfRsvp(),
                currentEvent.featuredPhotoId(),
                currentEvent.eventHosts(),
                currentEvent.topics(),
                currentEvent.attributes(),
                currentEvent.speakerName(),
                currentEvent.speakerBio(),
                currentEvent.speakerCompany(),
                currentEvent.isPaidEvent(),
                currentEvent.feeAmount(),
                currentEvent.feeCurrency(),
                currentEvent.feeDescription(),
                currentEvent.rsvpOpenTime(),
                currentEvent.rsvpCloseTime(),
                currentEvent.guestLimit(),
                currentEvent.allowGuests(),
                currentEvent.createdAt(),
                OffsetDateTime.now(),
                meetupEventId,
                meetupEventUrl
            );
            
            eventDraftPort.saveEventDraft(publishedEvent);
            logger.info("Successfully published event {} to Meetup with ID: {}", eventId, meetupEventId);
            
        } catch (Exception e) {
            // Log the error but don't throw - the Meetup event was created successfully
            logger.error("Failed to update local event status after successful Meetup creation. Event ID: {}, Meetup ID: {}", 
                        eventId, meetupEventId, e);
            throw new MeetupApiException("Event was created on Meetup (ID: " + meetupEventId + 
                                       ") but failed to update local status: " + e.getMessage(), e);
        }
    }
    
    /**
     * Sync an already published event with Meetup
     * @param eventId The ID of the event draft to sync
     * @throws IllegalStateException if the event is not published
     * @throws MeetupApiException if the API call fails
     */
    public void syncWithMeetup(Long eventId) throws MeetupApiException {
        EventDraftRecord event = eventDraftPort.findById(eventId)
            .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));
            
        if (event.status() != EventDraftRecord.EventDraftStatus.PUBLISHED || event.meetupEventId() == null) {
            throw new IllegalStateException("Event is not published to Meetup");
        }
        
        try {
            // Generate updated description
            String description = generateDescription(event);
            
            // Update event on Meetup
            meetupApiPort.updateEvent(event.meetupEventId(), event, description);
            
            // Update timestamp
            EventDraftRecord syncedEvent = new EventDraftRecord(
                event.id(),
                event.title(),
                event.description(),
                event.startDateTime(),
                event.duration(),
                event.venueId(),
                event.howToFindUs(),
                event.latitude(),
                event.longitude(),
                event.status(),
                event.publishStatus(),
                event.question(),
                event.selfRsvp(),
                event.featuredPhotoId(),
                event.eventHosts(),
                event.topics(),
                event.attributes(),
                event.speakerName(),
                event.speakerBio(),
                event.speakerCompany(),
                event.isPaidEvent(),
                event.feeAmount(),
                event.feeCurrency(),
                event.feeDescription(),
                event.rsvpOpenTime(),
                event.rsvpCloseTime(),
                event.guestLimit(),
                event.allowGuests(),
                event.createdAt(),
                OffsetDateTime.now(),
                event.meetupEventId(),
                event.meetupEventUrl()
            );
            
            eventDraftPort.saveEventDraft(syncedEvent);
            logger.info("Successfully synced event {} with Meetup", eventId);
            
        } catch (Exception e) {
            logger.error("Failed to sync event {} with Meetup", eventId, e);
            throw new MeetupApiException("Failed to sync event with Meetup: " + e.getMessage(), e);
        }
    }
    
    /**
     * Generate the Meetup description for an event
     */
    private String generateDescription(EventDraftRecord event) {
        List<TalkRecord> talks = talkPort.findByEventDraftId(event.id());
        
        Map<Long, SpeakerRecord> speakers = talks.stream()
            .flatMap(talk -> talk.speakerIds().stream())
            .distinct()
            .map(speakerPort::findById)
            .filter(opt -> opt.isPresent())
            .map(opt -> opt.get())
            .collect(Collectors.toMap(SpeakerRecord::id, speaker -> speaker, (s1, s2) -> s1));
            
        return descriptionGenerator.generateDescription(event, talks, speakers);
    }
    
    /**
     * Mark an event as failed to publish
     */
    private void markEventAsFailed(EventDraftRecord event) {
        EventDraftRecord failedEvent = new EventDraftRecord(
            event.id(),
            event.title(),
            event.description(),
            event.startDateTime(),
            event.duration(),
            event.venueId(),
            event.howToFindUs(),
            event.latitude(),
            event.longitude(),
            EventDraftRecord.EventDraftStatus.PUBLISH_FAILED,
            event.publishStatus(),
            event.question(),
            event.selfRsvp(),
            event.featuredPhotoId(),
            event.eventHosts(),
            event.topics(),
            event.attributes(),
            event.speakerName(),
            event.speakerBio(),
            event.speakerCompany(),
            event.isPaidEvent(),
            event.feeAmount(),
            event.feeCurrency(),
            event.feeDescription(),
            event.rsvpOpenTime(),
            event.rsvpCloseTime(),
            event.guestLimit(),
            event.allowGuests(),
            event.createdAt(),
            OffsetDateTime.now(),
            event.meetupEventId(),
            event.meetupEventUrl()
        );
        
        eventDraftPort.saveEventDraft(failedEvent);
    }
    
    /**
     * Validate that an event has all required fields for publishing
     */
    private void validateEventForPublishing(EventDraftRecord event) {
        if (event.title() == null || event.title().trim().isEmpty()) {
            throw new IllegalStateException("Event title is required");
        }
        
        if (event.description() == null || event.description().trim().isEmpty()) {
            throw new IllegalStateException("Event description is required");
        }
        
        if (event.startDateTime() == null) {
            throw new IllegalStateException("Event start date/time is required");
        }
        
        if (event.startDateTime().isBefore(OffsetDateTime.now())) {
            throw new IllegalStateException("Event start date/time must be in the future");
        }
        
        if (event.duration() == null || event.duration().trim().isEmpty()) {
            throw new IllegalStateException("Event duration is required");
        }
    }
}