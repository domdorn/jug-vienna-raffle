package com.dominikdorn.javavienna.portal.usecase.admin.sponsorship;

import java.util.List;

/**
 * Use case for retrieving all available sponsorship levels.
 */
public interface GetSponsorshipLevelsUseCase {
    
    /**
     * Get all available sponsorship levels sorted alphabetically.
     * 
     * @return List of available sponsorship levels
     */
    List<String> execute();
}