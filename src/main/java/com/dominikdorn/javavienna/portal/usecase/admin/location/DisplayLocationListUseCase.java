package com.dominikdorn.javavienna.portal.usecase.admin.location;

import com.dominikdorn.javavienna.portal.usecase.admin.location.dto.LocationListAdminViewData;

/**
 * Use case for displaying the list of locations in the admin interface.
 */
public interface DisplayLocationListUseCase {
    
    /**
     * Executes the use case to retrieve location list data.
     * 
     * @return The location list data for display
     */
    LocationListAdminViewData execute();
}