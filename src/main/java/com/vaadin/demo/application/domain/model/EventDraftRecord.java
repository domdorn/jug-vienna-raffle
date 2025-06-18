package com.vaadin.demo.application.domain.model;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Domain record representing an event draft that can be created locally
 * and later published to Meetup via GraphQL API
 */
public record EventDraftRecord(
    Long id,
    
    // Core event information
    String title,                    // Required - event name (1-80 chars)
    String description,              // Required - HTML description (max 50000 chars)
    OffsetDateTime startDateTime,    // Required - event start time
    String duration,                 // Optional - ISO 8601 duration format (e.g. "PT2H30M")
    
    // Location information
    String venueId,                  // Optional - venue ID or "online" for online events
    String howToFindUs,              // Optional - location description or URL for online events
    Double latitude,                 // Optional - custom location latitude
    Double longitude,                // Optional - custom location longitude
    
    // Event settings
    EventDraftStatus status,         // Local status (DRAFT, READY_TO_PUBLISH, PUBLISHED)
    String publishStatus,            // Meetup publish status (DRAFT, PUBLISHED)
    String question,                 // Optional - RSVP question (max 250 chars)
    Boolean selfRsvp,                // Whether creator auto-RSVPs (default true)
    
    // Advanced settings
    Integer featuredPhotoId,         // Optional - group photo ID
    List<Integer> eventHosts,        // Optional - additional host member IDs (max 5)
    List<String> topics,             // Optional - topic IDs to associate
    List<String> attributes,         // Optional - attribute IDs
    
    // Speaker information
    String speakerName,              // Optional - speaker name
    String speakerBio,               // Optional - speaker bio
    String speakerCompany,           // Optional - speaker company
    
    // Fee settings (for paid events)
    Boolean isPaidEvent,             // Whether this is a paid event
    Double feeAmount,                // Fee amount if paid
    String feeCurrency,              // Fee currency (e.g. "EUR")
    String feeDescription,           // Fee description
    
    // RSVP settings
    OffsetDateTime rsvpOpenTime,     // When RSVPs open
    OffsetDateTime rsvpCloseTime,    // When RSVPs close
    Integer guestLimit,              // Maximum attendees
    Boolean allowGuests,             // Whether guests are allowed
    
    // Metadata
    OffsetDateTime createdAt,        // When draft was created locally
    OffsetDateTime updatedAt,        // When draft was last modified
    String meetupEventId,            // Meetup event ID after publishing (null for drafts)
    String meetupEventUrl           // Meetup event URL after publishing (null for drafts)
) {
    
    public enum EventDraftStatus {
        DRAFT,               // Local draft, not ready for publishing
        READY_TO_PUBLISH,    // Ready to be published to Meetup
        PUBLISHED,           // Successfully published to Meetup
        PUBLISH_FAILED       // Failed to publish to Meetup
    }
    
    /**
     * Create an empty event draft
     */
    public static EventDraftRecord empty() {
        return new EventDraftRecord(
            null, "", "", null, "PT2H",
            null, null, null, null,
            EventDraftStatus.DRAFT, "DRAFT", null, true,
            null, List.of(), List.of(), List.of(),
            null, null, null,
            false, null, "EUR", null,
            null, null, null, false,
            OffsetDateTime.now(), OffsetDateTime.now(), null, null
        );
    }
    
    /**
     * Create a copy with updated timestamp
     */
    public EventDraftRecord withUpdatedAt(OffsetDateTime updatedAt) {
        return new EventDraftRecord(
            id, title, description, startDateTime, duration,
            venueId, howToFindUs, latitude, longitude,
            status, publishStatus, question, selfRsvp,
            featuredPhotoId, eventHosts, topics, attributes,
            speakerName, speakerBio, speakerCompany,
            isPaidEvent, feeAmount, feeCurrency, feeDescription,
            rsvpOpenTime, rsvpCloseTime, guestLimit, allowGuests,
            createdAt, updatedAt, meetupEventId, meetupEventUrl
        );
    }
    
    /**
     * Create a copy with published status and Meetup information
     */
    public EventDraftRecord withPublished(String meetupEventId, String meetupEventUrl) {
        return new EventDraftRecord(
            id, title, description, startDateTime, duration,
            venueId, howToFindUs, latitude, longitude,
            EventDraftStatus.PUBLISHED, "PUBLISHED", question, selfRsvp,
            featuredPhotoId, eventHosts, topics, attributes,
            speakerName, speakerBio, speakerCompany,
            isPaidEvent, feeAmount, feeCurrency, feeDescription,
            rsvpOpenTime, rsvpCloseTime, guestLimit, allowGuests,
            createdAt, OffsetDateTime.now(), meetupEventId, meetupEventUrl
        );
    }
    
    /**
     * Check if this draft is ready to be published
     */
    public boolean isReadyToPublish() {
        return title != null && !title.trim().isEmpty() 
            && description != null && !description.trim().isEmpty()
            && startDateTime != null
            && status == EventDraftStatus.READY_TO_PUBLISH;
    }
    
    /**
     * Check if this draft has been published to Meetup
     */
    public boolean isPublished() {
        return status == EventDraftStatus.PUBLISHED && meetupEventId != null;
    }
}