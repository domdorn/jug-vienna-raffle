package com.dominikdorn.javavienna.portal.usecase.participant;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;

import java.util.List;

public interface GetParticipantsForEventUseCase {
    
    List<ParticipantRecord> execute(EventRecord event);
}