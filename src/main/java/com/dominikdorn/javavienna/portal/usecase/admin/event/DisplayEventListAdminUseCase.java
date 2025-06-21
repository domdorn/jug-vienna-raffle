package com.dominikdorn.javavienna.portal.usecase.admin.event;

import com.dominikdorn.javavienna.portal.usecase.UseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.event.dto.EventListAdminViewData;

/**
 * Use case for displaying the admin event list.
 * Returns all events with admin-specific information like status, talk count, etc.
 */
public interface DisplayEventListAdminUseCase extends UseCase<DisplayEventListAdminUseCase.Input, EventListAdminViewData> {
    
    record Input(
        String searchTerm,
        String statusFilter
    ) {
        public static Input all() {
            return new Input(null, null);
        }
        
        public static Input withSearch(String searchTerm) {
            return new Input(searchTerm, null);
        }
        
        public static Input withStatus(String statusFilter) {
            return new Input(null, statusFilter);
        }
    }
}