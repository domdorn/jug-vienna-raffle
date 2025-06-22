package com.dominikdorn.javavienna.portal.usecase.participant;

import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;

public interface MarkParticipantAttendedAndEnteredRaffleUseCase {
    
    ParticipantRecord execute(Long participantId);
}