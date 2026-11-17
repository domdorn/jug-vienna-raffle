package com.dominikdorn.javavienna.portal.usecase.meetup.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.port.out.MeetupClientPort;
import com.dominikdorn.javavienna.portal.usecase.meetup.GetExternalEventsUseCase;

@Service
public class GetExternalEventsUseCaseImpl implements GetExternalEventsUseCase {

  private final MeetupClientPort meetupClientPort;

  public GetExternalEventsUseCaseImpl(MeetupClientPort meetupClientPort) {
    this.meetupClientPort = meetupClientPort;
  }

  @Override
  public List<EventRecord> execute() {
    return meetupClientPort.getEvents();
  }
}
