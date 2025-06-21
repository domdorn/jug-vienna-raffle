package com.dominikdorn.javavienna.portal.usecase.admin.sponsorship;

import java.util.List;

/**
 * Use case for managing sponsorship levels (Gold, Silver, Bronze, etc).
 */
public interface ManageSponsorshipLevelUseCase {
    
    /**
     * Get all available sponsorship levels.
     * 
     * @return List of available sponsorship levels
     */
    List<String> getAvailableLevels();
    
    /**
     * Add a new sponsorship level.
     * 
     * @param level The new sponsorship level to add
     * @return Result of the operation
     */
    Result addLevel(String level);
    
    /**
     * Remove a sponsorship level.
     * 
     * @param level The sponsorship level to remove
     * @return Result of the operation
     */
    Result removeLevel(String level);
    
    /**
     * Check if a sponsorship level exists.
     * 
     * @param level The sponsorship level to check
     * @return true if the level exists, false otherwise
     */
    boolean levelExists(String level);
    
    /**
     * Result of sponsorship level management operations.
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