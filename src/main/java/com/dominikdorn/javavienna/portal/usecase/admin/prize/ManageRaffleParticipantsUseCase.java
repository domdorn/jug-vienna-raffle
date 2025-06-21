package com.dominikdorn.javavienna.portal.usecase.admin.prize;

import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import java.util.List;

/**
 * Use case for managing raffle participants (updating their raffle eligibility status).
 */
public interface ManageRaffleParticipantsUseCase {
    
    /**
     * Executes the use case to update participant raffle status.
     * 
     * @param input The input containing participant and status information
     * @return The result of the operation
     */
    Result execute(Input input);
    
    /**
     * Input record for managing raffle participants.
     * 
     * @param participantId The ID of the participant to update
     * @param action The action to perform (ENTER_RAFFLE, MARK_ATTENDED, MARK_NO_SHOW, RESET_STATUS)
     */
    record Input(
        Long participantId,
        Action action
    ) {}
    
    /**
     * Actions that can be performed on participants
     */
    enum Action {
        ENTER_RAFFLE,
        MARK_ATTENDED_AND_ENTER_RAFFLE,
        MARK_NO_SHOW_AND_ENTER_RAFFLE,
        RESET_STATUS
    }
    
    /**
     * Result of the manage participants operation.
     * 
     * @param success Whether the operation was successful
     * @param participant The updated participant if successful
     * @param errorMessage Error message if the operation failed
     */
    record Result(
        boolean success,
        ParticipantRecord participant,
        String errorMessage
    ) {
        /**
         * Create a successful result
         */
        public static Result createSuccess(ParticipantRecord participant) {
            return new Result(true, participant, null);
        }
        
        /**
         * Create a failure result
         */
        public static Result createFailure(String errorMessage) {
            return new Result(false, null, errorMessage);
        }
    }
    
    /**
     * Get raffle-eligible participants for an event
     * 
     * @param eventId The event ID
     * @return List of eligible participants
     */
    List<ParticipantRecord> getRaffleEligibleParticipants(Long eventId);
}