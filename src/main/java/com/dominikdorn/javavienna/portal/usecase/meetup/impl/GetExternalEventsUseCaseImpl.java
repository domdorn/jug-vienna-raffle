package com.dominikdorn.javavienna.portal.usecase.meetup.impl;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.port.out.MeetupClientPort;
import com.dominikdorn.javavienna.portal.usecase.meetup.GetExternalEventsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GetExternalEventsUseCaseImpl implements GetExternalEventsUseCase {
    
    private final MeetupClientPort meetupClientPort;
    
    @Override
    public List<EventRecord> execute() {
        return meetupClientPort.getEvents();
    }
}