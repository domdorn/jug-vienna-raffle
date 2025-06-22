package com.dominikdorn.javavienna.portal.usecase.raffle;

import com.dominikdorn.javavienna.portal.usecase.UseCase;

/**
 * Use case for awarding a prize to a participant.
 */
public interface AwardPrizeToParticipantUseCase extends UseCase<AwardPrizeToParticipantUseCase.Input, Void> {
    
    /**
     * Input for awarding a prize.
     * @param prizeId the ID of the prize to award
     * @param participantId the ID of the participant who won
     */
    record Input(
        Long prizeId,
        Long participantId
    ) {}
}