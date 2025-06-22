package com.dominikdorn.javavienna.portal.usecase.participant.impl;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.usecase.participant.GetRaffleEligibleParticipantsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetRaffleEligibleParticipantsUseCaseImpl implements GetRaffleEligibleParticipantsUseCase {
    
    private final MeetupPort meetupPort;
    
    @Override
    public List<ParticipantRecord> execute(EventRecord event) {
        return meetupPort.getRaffleEligibleParticipants(event);
    }
}