package com.dominikdorn.javavienna.portal.usecase.participant.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.usecase.participant.ImportEventUseCase;

@Service
@Transactional
public class ImportEventUseCaseImpl implements ImportEventUseCase {

  private final MeetupPort meetupPort;

  public ImportEventUseCaseImpl(MeetupPort meetupPort) {
    this.meetupPort = meetupPort;
  }

  @Override
  public EventRecord execute(String meetupId) {
    return meetupPort.importEvent(meetupId);
  }
}
