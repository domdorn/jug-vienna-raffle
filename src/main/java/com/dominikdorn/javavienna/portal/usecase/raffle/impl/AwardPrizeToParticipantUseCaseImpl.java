package com.dominikdorn.javavienna.portal.usecase.raffle.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import com.dominikdorn.javavienna.portal.domain.model.PrizeRecord;
import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.port.out.PrizePort;
import com.dominikdorn.javavienna.portal.usecase.raffle.AwardPrizeToParticipantUseCase;

@Service
@Transactional
public class AwardPrizeToParticipantUseCaseImpl implements AwardPrizeToParticipantUseCase {

  private final PrizePort prizePort;
  private final MeetupPort meetupPort;

  public AwardPrizeToParticipantUseCaseImpl(PrizePort prizePort, MeetupPort meetupPort) {
    this.prizePort = prizePort;
    this.meetupPort = meetupPort;
  }

  @Override
  public Void execute(Input input) {
    // Get the prize
    PrizeRecord prize =
        prizePort
            .findById(input.prizeId())
            .orElseThrow(() -> new IllegalArgumentException("Prize not found: " + input.prizeId()));

    // Get the participant
    ParticipantRecord participant =
        meetupPort
            .getParticipantById(input.participantId())
            .orElseThrow(
                () ->
                    new IllegalArgumentException(
                        "Participant not found: " + input.participantId()));

    // Validate prize is not already awarded
    if (prize.winner() != null) {
      throw new IllegalStateException("Prize already awarded to another participant");
    }

    // Award the prize
    prizePort.awardPrize(prize, participant);

    return null;
  }
}
