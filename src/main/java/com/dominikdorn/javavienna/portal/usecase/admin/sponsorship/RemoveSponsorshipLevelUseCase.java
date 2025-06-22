package com.dominikdorn.javavienna.portal.usecase.admin.sponsorship;

/**
 * Use case for removing a sponsorship level.
 */
public interface RemoveSponsorshipLevelUseCase {
    
    /**
     * Remove a sponsorship level.
     * 
     * @param input The input containing the sponsorship level to remove
     * @return Result of the operation
     */
    Result execute(Input input);
    
    /**
     * Input for removing a sponsorship level.
     * 
     * @param level The sponsorship level to remove
     */
    record Input(String level) {}
    
    /**
     * Result of the remove sponsorship level operation.
     * 
     * @param success Whether the operation was successful
     * @param errorMessage Error message if the operation failed
     */
    record Result(
        boolean success,
        String errorMessage
    ) {
        public static Result createSuccess() {
            return new Result(true, null);
        }
        
        public static Result createFailure(String errorMessage) {
            return new Result(false, errorMessage);
        }
    }
}