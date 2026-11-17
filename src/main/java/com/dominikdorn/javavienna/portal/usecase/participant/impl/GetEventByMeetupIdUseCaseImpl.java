package com.dominikdorn.javavienna.portal.usecase.participant.impl;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.usecase.participant.GetEventByMeetupIdUseCase;

@Service
@Transactional(readOnly = true)
public class GetEventByMeetupIdUseCaseImpl implements GetEventByMeetupIdUseCase {

  private final MeetupPort meetupPort;

  public GetEventByMeetupIdUseCaseImpl(MeetupPort meetupPort) {
    this.meetupPort = meetupPort;
  }

  @Override
  public Optional<EventRecord> execute(String meetupId) {
    return meetupPort.getEventByMeetupId(meetupId);
  }
}
