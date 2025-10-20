package com.dominikdorn.javavienna.portal.usecase.participant;

import java.util.Optional;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;

public interface GetEventByMeetupIdUseCase {

  Optional<EventRecord> execute(String meetupId);
}
