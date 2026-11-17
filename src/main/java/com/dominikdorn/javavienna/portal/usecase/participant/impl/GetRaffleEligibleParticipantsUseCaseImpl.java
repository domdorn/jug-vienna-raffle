package com.dominikdorn.javavienna.portal.usecase.participant.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.usecase.participant.GetRaffleEligibleParticipantsUseCase;

@Service
@Transactional(readOnly = true)
public class GetRaffleEligibleParticipantsUseCaseImpl
    implements GetRaffleEligibleParticipantsUseCase {

  private final MeetupPort meetupPort;

  public GetRaffleEligibleParticipantsUseCaseImpl(MeetupPort meetupPort) {
    this.meetupPort = meetupPort;
  }

  @Override
  public List<ParticipantRecord> execute(EventRecord event) {
    return meetupPort.getRaffleEligibleParticipants(event);
  }
}
