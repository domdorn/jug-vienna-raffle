package com.dominikdorn.javavienna.portal.usecase.admin.talk.dto;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Data transfer object containing talk data for the admin list view.
 */
public record TalkListAdminViewData(
    Long eventId,
    String eventTitle,
    List<TalkAdminItem> talks,
    int totalCount
) {
    
    /**
     * Represents a talk in the admin list with speaker information.
     */
    public record TalkAdminItem(
        Long id,
        String title,
        String description,
        int orderPosition,
        List<SpeakerRecord> speakers,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
    ) {
        /**
         * Get speaker names as a comma-separated string.
         */
        public String getSpeakerNames() {
            if (speakers == null || speakers.isEmpty()) {
                return "No speakers assigned";
            }
            return speakers.stream()
                .map(SpeakerRecord::name)
                .reduce((a, b) -> a + ", " + b)
                .orElse("");
        }
        
        /**
         * Check if talk has speakers.
         */
        public boolean hasSpeakers() {
            return speakers != null && !speakers.isEmpty();
        }
    }
}