package com.dominikdorn.javavienna.portal.usecase.admin.prize;

/**
 * Use case for deleting a prize.
 */
public interface DeletePrizeUseCase {
    
    /**
     * Executes the use case to delete a prize.
     * 
     * @param prizeId The ID of the prize to delete
     * @return The result of the deletion attempt
     */
    Result execute(Long prizeId);
    
    /**
     * Result of the delete prize operation.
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
        public static Result createSuccess() {
            return new Result(true, null);
        }
        
        /**
         * Create a failure result
         */
        public static Result createFailure(String errorMessage) {
            return new Result(false, errorMessage);
        }
    }
}