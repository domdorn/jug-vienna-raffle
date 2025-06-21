package com.dominikdorn.javavienna.portal.usecase.admin.prize.impl;

import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import com.dominikdorn.javavienna.portal.domain.model.PrizeRecord;
import com.dominikdorn.javavienna.portal.domain.model.MemberRecord;
import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.port.in.ParticipantApplicationService;
import com.dominikdorn.javavienna.portal.port.out.PrizePort;
import com.dominikdorn.javavienna.portal.usecase.admin.prize.RunRaffleUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class RunRaffleUseCaseImpl implements RunRaffleUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(RunRaffleUseCaseImpl.class);
    
    private final PrizePort prizePort;
    private final ParticipantApplicationService participantService;
    
    @Override
    public Result execute(Input input) {
        try {
            // Validate input
            if (input.prizeId() == null) {
                return Result.createFailure("Prize ID is required");
            }
            
            if (input.participantId() == null) {
                return Result.createFailure("Participant ID is required");
            }
            
            // Check if prize exists
            var prizeOpt = prizePort.getPrizeById(input.prizeId());
            if (prizeOpt.isEmpty()) {
                return Result.createFailure("Prize not found with ID: " + input.prizeId());
            }
            
            PrizeRecord prize = prizeOpt.get();
            
            // Check if prize is already won
            if (prize.winner() != null) {
                return Result.createFailure("Prize has already been won by " + 
                    prize.winner().member().name());
            }
            
            // Check if participant exists
            var participantFormOpt = participantService.getParticipantFormById(input.participantId());
            if (participantFormOpt.isEmpty()) {
                return Result.createFailure("Participant not found with ID: " + input.participantId());
            }
            
            var participantForm = participantFormOpt.get();
            // Convert to ParticipantRecord
            EventRecord event = EventRecord.simple(participantForm.eventId(), null, participantForm.eventTitle());
            MemberRecord member = MemberRecord.simple(participantForm.memberId(), null, participantForm.memberName());
            ParticipantRecord participant = participantForm.toParticipantRecord(member, event);
            
            // Check if participant is eligible for raffle
            if (!participant.hasEnteredRaffle()) {
                return Result.createFailure("Participant has not entered the raffle");
            }
            
            // Award the prize
            PrizeRecord awardedPrize = prizePort.awardPrize(prize, participant);
            
            logger.info("Awarded prize '{}' (ID: {}) to participant '{}' (ID: {})", 
                awardedPrize.name(), awardedPrize.id(),
                participant.member().name(), participant.id());
            
            return Result.createSuccess(awardedPrize, participant);
            
        } catch (Exception e) {
            logger.error("Error awarding prize {} to participant {}", 
                input.prizeId(), input.participantId(), e);
            return Result.createFailure("Failed to award prize: " + e.getMessage());
        }
    }
}