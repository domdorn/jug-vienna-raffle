package com.dominikdorn.javavienna.portal.usecase.participant.impl;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.usecase.participant.GetEventByMeetupIdUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetEventByMeetupIdUseCaseImpl implements GetEventByMeetupIdUseCase {
    
    private final MeetupPort meetupPort;
    
    @Override
    public Optional<EventRecord> execute(String meetupId) {
        return meetupPort.getEventByMeetupId(meetupId);
    }
}