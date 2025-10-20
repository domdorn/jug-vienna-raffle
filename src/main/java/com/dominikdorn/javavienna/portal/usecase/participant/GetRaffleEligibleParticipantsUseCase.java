package com.dominikdorn.javavienna.portal.usecase.participant;

import java.util.List;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;

public interface GetRaffleEligibleParticipantsUseCase {

  List<ParticipantRecord> execute(EventRecord event);
}
