package com.dominikdorn.javavienna.portal.usecase.event.dto;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Data transfer object containing all data needed to display the event list view.
 */
public record EventListViewData(
    List<EventListItem> events,
    int totalEvents,
    int upcomingEvents,
    int pastEvents
) {
    
    /**
     * Represents a single event in the list with all display-relevant data.
     */
    public record EventListItem(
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
}