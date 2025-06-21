package com.dominikdorn.javavienna.portal.usecase.admin.sponsorship;

import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.dto.SponsorshipListAdminViewData;

/**
 * Use case for displaying the list of sponsorships in the admin interface.
 */
public interface DisplaySponsorshipListUseCase {
    
    /**
     * Executes the use case to retrieve sponsorship list data.
     * 
     * @return The sponsorship list data for display
     */
    SponsorshipListAdminViewData execute();
}