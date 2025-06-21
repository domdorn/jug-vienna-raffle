package com.dominikdorn.javavienna.portal.usecase.admin.event.dto;

import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * Data transfer object containing all event data for the admin list view.
 */
public record EventListAdminViewData(
    List<EventAdminItem> events,
    int totalCount
) {
    
    /**
     * Represents an event in the admin list.
     */
    public record EventAdminItem(
        Long id,
        String title,
        String description,
        OffsetDateTime startDateTime,
        ZonedDateTime viennaStartTime,
        String status,
        String displayStatus,
        Long meetupEventId,
        String meetupEventUrl,
        Boolean prizesEnabled,
        int talkCount,
        int participantCount,
        boolean canEdit,
        boolean canDuplicate,
        boolean canPublishToMeetup,
        boolean canSyncWithMeetup,
        boolean hasFailedStatus
    ) {
        /**
         * Get formatted date string for display.
         */
        public String getFormattedDate() {
            if (viennaStartTime == null) {
                return "Not scheduled";
            }
            return viennaStartTime.format(java.time.format.DateTimeFormatter.ofPattern("d MMMM yyyy 'at' HH:mm"));
        }
        
        /**
         * Check if this event is in the past.
         */
        public boolean isPastEvent() {
            return startDateTime != null && startDateTime.isBefore(OffsetDateTime.now());
        }
    }
}