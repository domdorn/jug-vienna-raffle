package com.dominikdorn.javavienna.portal.usecase.speaker;

import com.dominikdorn.javavienna.portal.usecase.UseCase;
import com.dominikdorn.javavienna.portal.usecase.speaker.dto.SpeakerListViewData;

/**
 * Use case for displaying the list of all active speakers.
 * Returns data optimized for the speakers grid view.
 */
public interface DisplaySpeakerListUseCase extends UseCase<DisplaySpeakerListUseCase.Input, SpeakerListViewData> {
    
    /**
     * Input for the speaker list display use case.
     * @param searchTerm Optional search term to filter speakers by name, company, or bio
     */
    record Input(String searchTerm) {
        
        /**
         * Create input with no search term (display all speakers).
         */
        public static Input all() {
            return new Input(null);
        }
        
        /**
         * Create input with a search term.
         */
        public static Input search(String searchTerm) {
            return new Input(searchTerm);
        }
    }
}