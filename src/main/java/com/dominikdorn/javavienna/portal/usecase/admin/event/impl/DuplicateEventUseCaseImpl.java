package com.dominikdorn.javavienna.portal.usecase.admin.event.impl;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.port.out.TalkPort;
import com.dominikdorn.javavienna.portal.usecase.admin.event.DuplicateEventUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DuplicateEventUseCaseImpl implements DuplicateEventUseCase {
    
    private final EventDraftPort eventDraftPort;
    private final TalkPort talkPort;
    
    @Override
    public Result execute(Long eventId) {
        try {
            // Get the original event
            var originalEvent = eventDraftPort.getEventDraftById(eventId);
            if (originalEvent.isEmpty()) {
                return Result.failure("Event not found with ID: " + eventId);
            }
            
            var event = originalEvent.get();
            
            // Create a copy with new title and reset status
            String newTitle = event.title() + " (Copy)";
            EventDraftRecord duplicate = new EventDraftRecord(
                null, // New ID
                newTitle,
                event.description(),
                event.startDateTime(),
                event.duration(),
                event.venueId(),
                event.howToFindUs(),
                event.latitude(),
                event.longitude(),
                EventDraftRecord.EventDraftStatus.DRAFT,
                "DRAFT",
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
                null, // Reset timestamps
                null,
                null, // No Meetup ID
                null,
                null, // No meetupId
                EventDraftRecord.SyncStatus.NOT_SYNCED,
                null, // No lastSyncedAt
                null, // No token
                event.prizesEnabled(), // Keep prizesEnabled setting
                null, // No raffleExecutedAt
                List.of(), // No prizes yet
                List.of(), // No talks yet
                List.of() // No participants
            );
            
            // Save the duplicated event
            EventDraftRecord saved = eventDraftPort.saveEventDraft(duplicate);
            
            // Copy talks if any
            List<TalkRecord> talks = talkPort.findByEventId(eventId);
            for (TalkRecord talk : talks) {
                TalkRecord newTalk = TalkRecord.createNew(
                    talk.title(),
                    talk.description(),
                    talk.durationMinutes(),
                    talk.orderIndex(),
                    talk.speakerIds()
                );
                talkPort.save(newTalk, saved.id());
            }
            
            return Result.success(saved.id(), saved.title());
            
        } catch (Exception e) {
            return Result.failure("Error duplicating event: " + e.getMessage());
        }
    }
}