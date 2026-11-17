package com.dominikdorn.javavienna.portal.usecase.participant.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.usecase.participant.MarkParticipantNoShowAndEnteredRaffleUseCase;

@Service
@Transactional
public class MarkParticipantNoShowAndEnteredRaffleUseCaseImpl
    implements MarkParticipantNoShowAndEnteredRaffleUseCase {

  private final MeetupPort meetupPort;

  public MarkParticipantNoShowAndEnteredRaffleUseCaseImpl(MeetupPort meetupPort) {
    this.meetupPort = meetupPort;
  }

  @Override
  public ParticipantRecord execute(Long participantId) {
    return meetupPort.markParticipantNoShowAndEnteredRaffle(participantId);
  }
}
