package com.dominikdorn.javavienna.portal.usecase.raffle.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.usecase.raffle.UpdateParticipantRaffleStatusUseCase;

@Service
@Transactional
public class UpdateParticipantRaffleStatusUseCaseImpl
    implements UpdateParticipantRaffleStatusUseCase {

  private final MeetupPort meetupPort;

  public UpdateParticipantRaffleStatusUseCaseImpl(MeetupPort meetupPort) {
    this.meetupPort = meetupPort;
  }

  @Override
  public Void execute(Input input) {
    // Update based on action
    switch (input.action()) {
      case MARK_ATTENDED_AND_ENTERED:
        // Mark as attended and entered raffle
        meetupPort.markParticipantAttendedAndEnteredRaffle(input.participantId());
        break;

      case MARK_NO_SHOW:
        // Mark as no-show and entered raffle
        meetupPort.markParticipantNoShowAndEnteredRaffle(input.participantId());
        break;
    }

    return null;
  }
}
