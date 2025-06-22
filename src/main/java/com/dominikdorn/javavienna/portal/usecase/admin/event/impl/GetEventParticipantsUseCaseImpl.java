package com.dominikdorn.javavienna.portal.usecase.admin.event.impl;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.usecase.admin.event.GetEventParticipantsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetEventParticipantsUseCaseImpl implements GetEventParticipantsUseCase {
    
    private final MeetupPort meetupPort;
    
    @Override
    public Result execute(Input input) {
        if (input.meetupEventId() == null || input.meetupEventId().isBlank()) {
            return Result.failure("Meetup event ID is required");
        }
        
        Optional<EventRecord> eventOpt = meetupPort.getEventByMeetupId(input.meetupEventId());
        if (eventOpt.isEmpty()) {
            return Result.failure("Event not found with Meetup ID: " + input.meetupEventId());
        }
        
        EventRecord event = eventOpt.get();
        List<ParticipantRecord> participants = meetupPort.getParticipantsForEvent(event);
        
        return Result.success(event, participants);
    }
}