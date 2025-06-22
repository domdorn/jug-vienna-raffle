package com.dominikdorn.javavienna.portal.usecase.participant;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;

import java.util.List;

public interface GetRaffleEligibleParticipantsUseCase {
    
    List<ParticipantRecord> execute(EventRecord event);
}