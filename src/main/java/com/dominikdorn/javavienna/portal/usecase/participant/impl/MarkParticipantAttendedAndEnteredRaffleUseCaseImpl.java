package com.dominikdorn.javavienna.portal.usecase.participant.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.usecase.participant.MarkParticipantAttendedAndEnteredRaffleUseCase;

@Service
@Transactional
public class MarkParticipantAttendedAndEnteredRaffleUseCaseImpl
    implements MarkParticipantAttendedAndEnteredRaffleUseCase {

  private final MeetupPort meetupPort;

  public MarkParticipantAttendedAndEnteredRaffleUseCaseImpl(MeetupPort meetupPort) {
    this.meetupPort = meetupPort;
  }

  @Override
  public ParticipantRecord execute(Long participantId) {
    return meetupPort.markParticipantAttendedAndEnteredRaffle(participantId);
  }
}
