package com.dominikdorn.javavienna.portal.usecase.admin.sponsorship;

/**
 * Use case for deleting a sponsorship.
 */
public interface DeleteSponsorshipUseCase {
    
    /**
     * Executes the use case to delete a sponsorship.
     * 
     * @param input The input containing the sponsorship ID to delete
     * @return The result of the deletion attempt
     */
    Result execute(Input input);
    
    /**
     * Input record for deleting a sponsorship.
     * 
     * @param sponsorshipId The ID of the sponsorship to delete
     */
    record Input(Long sponsorshipId) {}
    
    /**
     * Result of the delete sponsorship operation.
     * 
     * @param success Whether the operation was successful
     * @param errorMessage Error message if the operation failed
     */
    record Result(
        boolean success,
        String errorMessage
    ) {
        /**
         * Create a successful result
         */
        public static Result deleteSuccess() {
            return new Result(true, null);
        }
        
        /**
         * Create a failure result
         */
        public static Result deleteFailure(String errorMessage) {
            return new Result(false, errorMessage);
        }
    }
}