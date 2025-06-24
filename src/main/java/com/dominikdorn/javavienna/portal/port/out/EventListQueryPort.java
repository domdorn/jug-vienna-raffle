package com.dominikdorn.javavienna.portal.port.out;

import java.time.OffsetDateTime;
import java.util.List;

public interface EventListQueryPort {
    
    /**
     * Event list item with all data needed for display.
     */
    record EventListItem(
        Long id,
        String title,
        String description,
        OffsetDateTime startDateTime,
        String duration,
        String venueType,
        String meetupEventUrl,
        boolean isUpcoming,
        int talkCount,
        int speakerCount,
        List<String> speakerNames,
        List<String> talkTitles,
        boolean hasPrizes
    ) {}
    
    /**
     * Find all published events with talks and speakers.
     */
    List<EventListItem> findAllPublishedEventsWithDetails();
    
    /**
     * Find upcoming published events with talks and speakers.
     */
    List<EventListItem> findUpcomingPublishedEventsWithDetails();
    
    /**
     * Find past published events with talks and speakers.
     */
    List<EventListItem> findPastPublishedEventsWithDetails();
}