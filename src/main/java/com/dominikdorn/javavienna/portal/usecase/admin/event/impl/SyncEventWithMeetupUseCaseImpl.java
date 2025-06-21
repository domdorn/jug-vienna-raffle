package com.dominikdorn.javavienna.portal.usecase.admin.event.impl;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.port.out.MeetupApiPort;
import com.dominikdorn.javavienna.portal.port.out.SpeakerPort;
import com.dominikdorn.javavienna.portal.port.out.TalkPort;
import com.dominikdorn.javavienna.portal.application.service.MeetupDescriptionGenerator;
import com.dominikdorn.javavienna.portal.usecase.admin.event.SyncEventWithMeetupUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class SyncEventWithMeetupUseCaseImpl implements SyncEventWithMeetupUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(SyncEventWithMeetupUseCaseImpl.class);
    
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
            
            // Check if event is published
            if (event.status() != EventDraftRecord.EventDraftStatus.PUBLISHED || event.meetupEventId() == null) {
                return Result.failure("Event is not published to Meetup");
            }
            
            try {
                // Generate updated description
                String description = generateDescription(event);
                
                // Update event on Meetup
                meetupApiPort.updateEvent(event.meetupEventId(), event, description);
                
                // Update sync timestamp
                OffsetDateTime syncTime = OffsetDateTime.now();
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
                    syncTime,
                    event.meetupEventId(),
                    event.meetupEventUrl(),
                    event.meetupId(),
                    EventDraftRecord.SyncStatus.SYNCED,
                    syncTime,
                    event.token(),
                    event.prizesEnabled(),
                    event.raffleExecutedAt(),
                    event.prizes(),
                    event.talks(),
                    event.participants()
                );
                
                eventDraftPort.saveEventDraft(syncedEvent);
                logger.info("Successfully synced event {} with Meetup", eventId);
                
                return Result.success(syncTime);
                
            } catch (Exception e) {
                logger.error("Failed to sync event {} with Meetup", eventId, e);
                return Result.failure("Failed to sync event with Meetup: " + e.getMessage());
            }
            
        } catch (IllegalArgumentException e) {
            return Result.failure(e.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error syncing event with Meetup", e);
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
}