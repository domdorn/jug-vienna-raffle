package com.dominikdorn.javavienna.portal.usecase.meetup.impl;

import com.dominikdorn.javavienna.portal.port.out.MeetupClientPort;
import com.dominikdorn.javavienna.portal.usecase.meetup.ExecuteMeetupLegacyQueryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ExecuteMeetupLegacyQueryUseCaseImpl implements ExecuteMeetupLegacyQueryUseCase {
    
    private final MeetupClientPort meetupClientPort;
    
    @Override
    public String execute(String query) {
        return meetupClientPort.executeLegacyQuery(query);
    }
}