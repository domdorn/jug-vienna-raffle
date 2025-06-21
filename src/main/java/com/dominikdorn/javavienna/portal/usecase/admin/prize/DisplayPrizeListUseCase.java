package com.dominikdorn.javavienna.portal.usecase.admin.prize;

import com.dominikdorn.javavienna.portal.usecase.admin.prize.dto.PrizeListAdminViewData;

/**
 * Use case for displaying the list of prizes for an event in the admin interface.
 */
public interface DisplayPrizeListUseCase {
    
    /**
     * Executes the use case to retrieve prize list data.
     * 
     * @param input The input containing the event ID
     * @return The prize list data for display
     */
    PrizeListAdminViewData execute(Input input);
    
    /**
     * Input record for the display prize list use case.
     * 
     * @param eventId The ID of the event to display prizes for
     */
    record Input(Long eventId) {}
}