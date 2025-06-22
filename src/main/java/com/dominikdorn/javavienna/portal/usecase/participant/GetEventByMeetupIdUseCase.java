package com.dominikdorn.javavienna.portal.usecase.participant;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;

import java.util.Optional;

public interface GetEventByMeetupIdUseCase {
    
    Optional<EventRecord> execute(String meetupId);
}