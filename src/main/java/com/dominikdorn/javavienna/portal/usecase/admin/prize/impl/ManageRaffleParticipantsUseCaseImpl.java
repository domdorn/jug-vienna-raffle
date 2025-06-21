package com.dominikdorn.javavienna.portal.usecase.admin.prize.impl;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.domain.model.MemberRecord;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import com.dominikdorn.javavienna.portal.port.in.ParticipantApplicationService;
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
    
    private final ParticipantApplicationService participantService;
    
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
            var participantFormOpt = participantService.getParticipantFormById(input.participantId());
            if (participantFormOpt.isEmpty()) {
                return Result.createFailure("Participant not found with ID: " + input.participantId());
            }
            
            ParticipantRecord updatedParticipant;
            
            switch (input.action()) {
                case ENTER_RAFFLE:
                    updatedParticipant = participantService.markParticipantEnteredRaffle(input.participantId());
                    logger.info("Marked participant {} as entered raffle", input.participantId());
                    break;
                    
                case MARK_ATTENDED_AND_ENTER_RAFFLE:
                    updatedParticipant = participantService.markParticipantAttendedAndEnteredRaffle(input.participantId());
                    logger.info("Marked participant {} as attended and entered raffle", input.participantId());
                    break;
                    
                case MARK_NO_SHOW_AND_ENTER_RAFFLE:
                    updatedParticipant = participantService.markParticipantNoShowAndEnteredRaffle(input.participantId());
                    logger.info("Marked participant {} as no-show and entered raffle", input.participantId());
                    break;
                    
                case RESET_STATUS:
                    // Reset raffle entry status by updating status
                    var form = participantService.updateParticipantRaffleStatus(input.participantId(), false);
                    // Convert back to ParticipantRecord
                    EventRecord event = EventRecord.simple(form.eventId(), null, form.eventTitle());
                    MemberRecord member = MemberRecord.simple(form.memberId(), null, form.memberName());
                    
                    updatedParticipant = form.toParticipantRecord(member, event);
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
        
        // Get event from service
        var eventFormOpt = participantService.getEventFormById(eventId);
        if (eventFormOpt.isEmpty()) {
            logger.warn("Event not found with ID: {}", eventId);
            return List.of();
        }
        
        var eventForm = eventFormOpt.get();
        // Create EventRecord for the service call
        EventRecord event = EventRecord.simple(
            eventForm.id(),
            eventForm.meetupId(),
            eventForm.title()
        );
        
        return participantService.getRaffleEligibleParticipants(event);
    }
}