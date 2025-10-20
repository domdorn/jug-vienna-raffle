package com.dominikdorn.javavienna.portal.usecase.participant;

import java.util.List;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;

public interface GetParticipantsForEventUseCase {

  List<ParticipantRecord> execute(EventRecord event);
}
