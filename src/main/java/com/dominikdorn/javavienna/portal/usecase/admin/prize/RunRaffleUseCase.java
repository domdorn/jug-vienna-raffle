package com.dominikdorn.javavienna.portal.usecase.admin.prize;

import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import com.dominikdorn.javavienna.portal.domain.model.PrizeRecord;

/**
 * Use case for running a raffle (awarding a prize to a participant).
 */
public interface RunRaffleUseCase {
    
    /**
     * Executes the use case to award a prize to a participant.
     * 
     * @param input The input containing winner and prize information
     * @return The result of the raffle operation
     */
    Result execute(Input input);
    
    /**
     * Input record for running the raffle.
     * 
     * @param prizeId The ID of the prize to award
     * @param participantId The ID of the participant who won
     */
    record Input(
        Long prizeId,
        Long participantId
    ) {}
    
    /**
     * Result of the raffle operation.
     * 
     * @param success Whether the operation was successful
     * @param prize The awarded prize if successful
     * @param winner The winner participant if successful
     * @param errorMessage Error message if the operation failed
     */
    record Result(
        boolean success,
        PrizeRecord prize,
        ParticipantRecord winner,
        String errorMessage
    ) {
        /**
         * Create a successful result
         */
        public static Result createSuccess(PrizeRecord prize, ParticipantRecord winner) {
            return new Result(true, prize, winner, null);
        }
        
        /**
         * Create a failure result
         */
        public static Result createFailure(String errorMessage) {
            return new Result(false, null, null, errorMessage);
        }
    }
}