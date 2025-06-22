package com.dominikdorn.javavienna.portal.usecase.participant.impl;

import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.usecase.participant.MarkParticipantNoShowAndEnteredRaffleUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class MarkParticipantNoShowAndEnteredRaffleUseCaseImpl implements MarkParticipantNoShowAndEnteredRaffleUseCase {
    
    private final MeetupPort meetupPort;
    
    @Override
    public ParticipantRecord execute(Long participantId) {
        return meetupPort.markParticipantNoShowAndEnteredRaffle(participantId);
    }
}