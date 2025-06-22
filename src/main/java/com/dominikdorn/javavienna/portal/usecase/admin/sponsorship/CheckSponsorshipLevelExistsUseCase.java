package com.dominikdorn.javavienna.portal.usecase.admin.sponsorship;

/**
 * Use case for checking if a sponsorship level exists.
 */
public interface CheckSponsorshipLevelExistsUseCase {
    
    /**
     * Check if a sponsorship level exists.
     * 
     * @param input The input containing the sponsorship level to check
     * @return true if the level exists, false otherwise
     */
    boolean execute(Input input);
    
    /**
     * Input for checking sponsorship level existence.
     * 
     * @param level The sponsorship level to check
     */
    record Input(String level) {}
}