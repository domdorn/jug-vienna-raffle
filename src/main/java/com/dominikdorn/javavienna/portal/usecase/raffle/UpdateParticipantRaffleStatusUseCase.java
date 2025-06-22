package com.dominikdorn.javavienna.portal.usecase.raffle;

import com.dominikdorn.javavienna.portal.usecase.UseCase;

/**
 * Use case for updating a participant's raffle status.
 */
public interface UpdateParticipantRaffleStatusUseCase extends UseCase<UpdateParticipantRaffleStatusUseCase.Input, Void> {
    
    /**
     * Input for updating participant raffle status.
     * @param participantId the ID of the participant
     * @param action the action to perform
     */
    record Input(
        Long participantId,
        RaffleAction action
    ) {}
    
    enum RaffleAction {
        MARK_ATTENDED_AND_ENTERED,    // Participant attended and entered raffle (declined prize)
        MARK_NO_SHOW                  // Participant was a no-show
    }
}