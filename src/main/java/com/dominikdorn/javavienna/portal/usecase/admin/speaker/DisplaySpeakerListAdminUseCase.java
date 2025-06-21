package com.dominikdorn.javavienna.portal.usecase.admin.speaker;

import com.dominikdorn.javavienna.portal.usecase.UseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.dto.SpeakerListAdminViewData;

/**
 * Use case for displaying the admin speaker list.
 * Returns all speakers with admin-specific information like badges, companies, and talk counts.
 */
public interface DisplaySpeakerListAdminUseCase extends UseCase<DisplaySpeakerListAdminUseCase.Input, SpeakerListAdminViewData> {
    
    record Input(
        String searchTerm,
        Boolean activeOnly
    ) {
        public static Input all() {
            return new Input(null, false);
        }
        
        public static Input forActiveOnly() {
            return new Input(null, true);
        }
        
        public static Input withSearch(String searchTerm) {
            return new Input(searchTerm, false);
        }
    }
}