package com.dominikdorn.javavienna.portal.usecase.admin.location;

/**
 * Use case for deleting a location.
 */
public interface DeleteLocationUseCase {
    
    /**
     * Executes the use case to delete a location.
     * 
     * @param input The input containing the location ID to delete
     * @return The result of the deletion attempt
     */
    Result execute(Input input);
    
    /**
     * Input record for deleting a location.
     * 
     * @param locationId The ID of the location to delete
     */
    record Input(Long locationId) {}
    
    /**
     * Result of the delete location operation.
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