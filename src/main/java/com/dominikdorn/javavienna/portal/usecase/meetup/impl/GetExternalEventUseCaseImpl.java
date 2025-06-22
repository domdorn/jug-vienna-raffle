package com.dominikdorn.javavienna.portal.usecase.meetup.impl;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.port.out.MeetupClientPort;
import com.dominikdorn.javavienna.portal.usecase.meetup.GetExternalEventUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GetExternalEventUseCaseImpl implements GetExternalEventUseCase {
    
    private final MeetupClientPort meetupClientPort;
    
    @Override
    public Optional<EventRecord> execute(String meetupId) {
        return meetupClientPort.getEvent(meetupId);
    }
}