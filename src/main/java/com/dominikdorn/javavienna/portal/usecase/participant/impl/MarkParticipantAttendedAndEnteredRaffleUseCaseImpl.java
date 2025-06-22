package com.dominikdorn.javavienna.portal.usecase.participant.impl;

import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.usecase.participant.MarkParticipantAttendedAndEnteredRaffleUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class MarkParticipantAttendedAndEnteredRaffleUseCaseImpl implements MarkParticipantAttendedAndEnteredRaffleUseCase {
    
    private final MeetupPort meetupPort;
    
    @Override
    public ParticipantRecord execute(Long participantId) {
        return meetupPort.markParticipantAttendedAndEnteredRaffle(participantId);
    }
}