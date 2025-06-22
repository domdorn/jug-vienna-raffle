package com.dominikdorn.javavienna.portal.usecase.participant;

import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;

public interface MarkParticipantNoShowAndEnteredRaffleUseCase {
    
    ParticipantRecord execute(Long participantId);
}