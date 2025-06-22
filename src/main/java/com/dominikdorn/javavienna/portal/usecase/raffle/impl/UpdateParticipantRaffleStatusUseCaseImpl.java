package com.dominikdorn.javavienna.portal.usecase.raffle.impl;

import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.usecase.raffle.UpdateParticipantRaffleStatusUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateParticipantRaffleStatusUseCaseImpl implements UpdateParticipantRaffleStatusUseCase {
    
    private final MeetupPort meetupPort;
    
    @Override
    public Void execute(Input input) {
        // Update based on action
        switch (input.action()) {
            case MARK_ATTENDED_AND_ENTERED:
                // Mark as attended and entered raffle
                meetupPort.markParticipantAttendedAndEnteredRaffle(input.participantId());
                break;
                
            case MARK_NO_SHOW:
                // Mark as no-show and entered raffle
                meetupPort.markParticipantNoShowAndEnteredRaffle(input.participantId());
                break;
        }
        
        return null;
    }
}