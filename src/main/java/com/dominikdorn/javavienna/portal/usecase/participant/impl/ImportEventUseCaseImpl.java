package com.dominikdorn.javavienna.portal.usecase.participant.impl;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.usecase.participant.ImportEventUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ImportEventUseCaseImpl implements ImportEventUseCase {
    
    private final MeetupPort meetupPort;
    
    @Override
    public EventRecord execute(String meetupId) {
        return meetupPort.importEvent(meetupId);
    }
}