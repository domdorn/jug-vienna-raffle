package com.dominikdorn.javavienna.portal.usecase.admin.event.impl;

import com.dominikdorn.javavienna.portal.common.exception.MeetupApiException;
import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.port.out.MeetupApiPort;
import com.dominikdorn.javavienna.portal.port.out.SpeakerPort;
import com.dominikdorn.javavienna.portal.port.out.TalkPort;
import com.dominikdorn.javavienna.portal.application.service.MeetupDescriptionGenerator;
import com.dominikdorn.javavienna.portal.usecase.admin.event.PublishEventToMeetupUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PublishEventToMeetupUseCaseImpl implements PublishEventToMeetupUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(PublishEventToMeetupUseCaseImpl.class);
    
    private final EventDraftPort eventDraftPort;
    private final TalkPort talkPort;
    private final SpeakerPort speakerPort;
    private final MeetupApiPort meetupApiPort;
    private final MeetupDescriptionGenerator descriptionGenerator;
    
    @Override
    public Result execute(Long eventId) {
        try {
            EventDraftRecord event = eventDraftPort.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));
            
            // Check if event is in correct status
            if (event.status() != EventDraftRecord.EventDraftStatus.READY_TO_PUBLISH &&
                event.status() != EventDraftRecord.EventDraftStatus.PUBLISH_FAILED) {
                return Result.failure("Event is not ready to publish. Current status: " + event.status());
            }
            
            // Validate required fields
            String validationError = validateEventForPublishing(event);
            if (validationError != null) {
                return Result.failure(validationError);
            }
            
            String meetupEventId = null;
            String meetupEventUrl = null;
            
            try {
                // Generate description
                String description = generateDescription(event);
                
                // Create event on Meetup
                meetupEventId = meetupApiPort.createEvent(event, description);
                meetupEventUrl = meetupApiPort.getEventUrl(meetupEventId);
                
            } catch (Exception e) {
                // Mark as failed
                try {
                    markEventAsFailed(event);
                } catch (Exception markFailedException) {
                    logger.warn("Could not mark event as failed due to: " + markFailedException.getMessage());
                }
                logger.error("Failed to create event on Meetup", e);
                return Result.failure("Failed to create event on Meetup: " + e.getMessage());
            }
            
            // Update local event with Meetup information
            try {
                eventDraftPort.markAsPublished(eventId, meetupEventId, meetupEventUrl);
                logger.info("Successfully published event {} to Meetup with ID: {}", eventId, meetupEventId);
                return Result.success(meetupEventId, meetupEventUrl);
                
            } catch (Exception e) {
                logger.error("Failed to update local event status after successful Meetup creation. Event ID: {}, Meetup ID: {}",
                            eventId, meetupEventId, e);
                return Result.failure("Event was created on Meetup (ID: " + meetupEventId +
                                    ") but failed to update local status: " + e.getMessage());
            }
            
        } catch (IllegalArgumentException e) {
            return Result.failure(e.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error publishing event to Meetup", e);
            return Result.failure("Unexpected error: " + e.getMessage());
        }
    }
    
    private String generateDescription(EventDraftRecord event) {
        List<TalkRecord> talks = talkPort.findByEventId(event.id());
        
        Map<Long, SpeakerRecord> speakers = talks.stream()
            .flatMap(talk -> talk.speakerIds().stream())
            .distinct()
            .map(speakerPort::findById)
            .filter(opt -> opt.isPresent())
            .map(opt -> opt.get())
            .collect(Collectors.toMap(SpeakerRecord::id, speaker -> speaker, (s1, s2) -> s1));
        
        return descriptionGenerator.generateDescription(event, talks, speakers);
    }
    
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    private void markEventAsFailed(EventDraftRecord event) {
        eventDraftPort.markPublishFailed(event.id());
    }
    
    private String validateEventForPublishing(EventDraftRecord event) {
        if (event.title() == null || event.title().trim().isEmpty()) {
            return "Event title is required";
        }
        
        if (event.description() == null || event.description().trim().isEmpty()) {
            return "Event description is required";
        }
        
        if (event.startDateTime() == null) {
            return "Event start date/time is required";
        }
        
        if (event.startDateTime().isBefore(OffsetDateTime.now())) {
            return "Event start date/time must be in the future";
        }
        
        if (event.duration() == null || event.duration().trim().isEmpty()) {
            return "Event duration is required";
        }
        
        return null; // No validation errors
    }
}