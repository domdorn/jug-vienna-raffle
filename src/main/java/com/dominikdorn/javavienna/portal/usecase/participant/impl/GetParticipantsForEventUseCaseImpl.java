package com.dominikdorn.javavienna.portal.usecase.participant.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.usecase.participant.GetParticipantsForEventUseCase;

@Service
@Transactional(readOnly = true)
public class GetParticipantsForEventUseCaseImpl implements GetParticipantsForEventUseCase {

  private final MeetupPort meetupPort;

  public GetParticipantsForEventUseCaseImpl(MeetupPort meetupPort) {
    this.meetupPort = meetupPort;
  }

  @Override
  public List<ParticipantRecord> execute(EventRecord event) {
    return meetupPort.getParticipantsForEvent(event);
  }
}
