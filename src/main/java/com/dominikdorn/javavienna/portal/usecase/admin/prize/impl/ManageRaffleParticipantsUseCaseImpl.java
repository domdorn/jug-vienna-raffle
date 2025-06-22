package com.dominikdorn.javavienna.portal.usecase.admin.prize.impl;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.usecase.admin.prize.ManageRaffleParticipantsUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ManageRaffleParticipantsUseCaseImpl implements ManageRaffleParticipantsUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(ManageRaffleParticipantsUseCaseImpl.class);
    
    private final MeetupPort meetupPort;
    
    @Override
    public Result execute(Input input) {
        try {
            // Validate input
            if (input.participantId() == null) {
                return Result.createFailure("Participant ID is required");
            }
            
            if (input.action() == null) {
                return Result.createFailure("Action is required");
            }
            
            // Check if participant exists
            var participantOpt = meetupPort.getParticipantById(input.participantId());
            if (participantOpt.isEmpty()) {
                return Result.createFailure("Participant not found with ID: " + input.participantId());
            }
            
            ParticipantRecord updatedParticipant;
            
            switch (input.action()) {
                case ENTER_RAFFLE:
                    updatedParticipant = meetupPort.markParticipantEnteredRaffle(input.participantId());
                    logger.info("Marked participant {} as entered raffle", input.participantId());
                    break;
                    
                case MARK_ATTENDED_AND_ENTER_RAFFLE:
                    updatedParticipant = meetupPort.markParticipantAttendedAndEnteredRaffle(input.participantId());
                    logger.info("Marked participant {} as attended and entered raffle", input.participantId());
                    break;
                    
                case MARK_NO_SHOW_AND_ENTER_RAFFLE:
                    updatedParticipant = meetupPort.markParticipantNoShowAndEnteredRaffle(input.participantId());
                    logger.info("Marked participant {} as no-show and entered raffle", input.participantId());
                    break;
                    
                case RESET_STATUS:
                    // Reset raffle entry status
                    updatedParticipant = meetupPort.markParticipantNotEnteredRaffle(input.participantId());
                    logger.info("Reset raffle status for participant {}", input.participantId());
                    break;
                    
                default:
                    return Result.createFailure("Unknown action: " + input.action());
            }
            
            return Result.createSuccess(updatedParticipant);
            
        } catch (Exception e) {
            logger.error("Error managing raffle participant {}", input.participantId(), e);
            return Result.createFailure("Failed to update participant: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ParticipantRecord> getRaffleEligibleParticipants(Long eventId) {
        if (eventId == null) {
            return List.of();
        }
        
        // Get event from port
        var eventOpt = meetupPort.getEventById(eventId);
        if (eventOpt.isEmpty()) {
            logger.warn("Event not found with ID: {}", eventId);
            return List.of();
        }
        
        EventRecord event = eventOpt.get();
        
        return meetupPort.getRaffleEligibleParticipants(event);
    }
}