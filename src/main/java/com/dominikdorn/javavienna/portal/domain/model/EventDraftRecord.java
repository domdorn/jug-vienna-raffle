package com.dominikdorn.javavienna.portal.domain.model;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Domain record representing an event that can be created locally and later exported to Meetup via
 * GraphQL API
 */
public record EventDraftRecord(
    Long id,

    // Core event information
    String title, // Required - event name (1-80 chars)
    String description, // Required - HTML description (max 50000 chars)
    OffsetDateTime startDateTime, // Required - event start time
    String duration, // Optional - ISO 8601 duration format (e.g. "PT2H30M")

    // Location information
    String venueId, // Optional - venue ID or "online" for online events
    String howToFindUs, // Optional - location description or URL for online events
    Double latitude, // Optional - custom location latitude
    Double longitude, // Optional - custom location longitude

    // Event settings
    EventDraftStatus status, // Local status (DRAFT, READY_TO_EXPORT, EXPORTED)
    String publishStatus, // Meetup export status (DRAFT, PUBLISHED)
    String question, // Optional - RSVP question (max 250 chars)
    Boolean selfRsvp, // Whether creator auto-RSVPs (default true)

    // Advanced settings
    Integer featuredPhotoId, // Optional - group photo ID
    List<Integer> eventHosts, // Optional - additional host member IDs (max 5)
    List<String> topics, // Optional - topic IDs to associate
    List<String> attributes, // Optional - attribute IDs

    // Speaker information
    String speakerName, // Optional - speaker name
    String speakerBio, // Optional - speaker bio
    String speakerCompany, // Optional - speaker company

    // Fee settings (for paid events)
    Boolean isPaidEvent, // Whether this is a paid event
    Double feeAmount, // Fee amount if paid
    String feeCurrency, // Fee currency (e.g. "EUR")
    String feeDescription, // Fee description

    // RSVP settings
    OffsetDateTime rsvpOpenTime, // When RSVPs open
    OffsetDateTime rsvpCloseTime, // When RSVPs close
    Integer guestLimit, // Maximum attendees
    Boolean allowGuests, // Whether guests are allowed

    // Metadata
    OffsetDateTime createdAt, // When event was created locally
    OffsetDateTime updatedAt, // When event was last modified
    String meetupEventId, // Meetup event ID after exporting (null for drafts)
    String meetupEventUrl, // Meetup event URL after exporting (null for drafts)

    // Meetup synchronization fields
    String meetupId, // Unique Meetup ID for synced events
    SyncStatus syncStatus, // Synchronization status
    OffsetDateTime lastSyncedAt, // Last sync timestamp
    String token, // Authentication token for updates

    // Prize/Raffle fields
    Boolean prizesEnabled, // Whether prizes are enabled for this event
    OffsetDateTime raffleExecutedAt, // When raffle was executed
    List<PrizeRecord> prizes, // List of prizes for this event

    // Relationships
    List<TalkRecord> talks, // List of talks for this event
    List<ParticipantRecord> participants // List of participants
    ) {

  public enum EventDraftStatus {
    DRAFT, // Local draft, not ready for exporting
    READY_TO_PUBLISH, // Ready to be exported to Meetup (keeping old name for compatibility)
    PUBLISHED, // Successfully exported to Meetup (keeping old name for compatibility)
    PUBLISH_FAILED // Failed to export to Meetup (keeping old name for compatibility)
  }

  public enum SyncStatus {
    NOT_SYNCED, // Event not synced with Meetup
    SYNCED, // Event synced with Meetup
    SYNC_FAILED // Sync with Meetup failed
  }

  /** Create an empty event */
  public static EventDraftRecord empty(Clock clock) {
    return new EventDraftRecord(
        null,
        "",
        "",
        null,
        "PT2H",
        null,
        null,
        null,
        null,
        EventDraftStatus.DRAFT,
        "DRAFT",
        null,
        true,
        null,
        List.of(),
        List.of(),
        List.of(),
        null,
        null,
        null,
        false,
        null,
        "EUR",
        null,
        null,
        null,
        null,
        false,
        OffsetDateTime.now(clock),
        OffsetDateTime.now(clock),
        null,
        null,
        null,
        SyncStatus.NOT_SYNCED,
        null,
        null,
        false,
        null,
        List.of(),
        List.of(),
        List.of());
  }

  /** Create a copy with updated timestamp */
  public EventDraftRecord withUpdatedAt(OffsetDateTime updatedAt) {
    return new EventDraftRecord(
        id,
        title,
        description,
        startDateTime,
        duration,
        venueId,
        howToFindUs,
        latitude,
        longitude,
        status,
        publishStatus,
        question,
        selfRsvp,
        featuredPhotoId,
        eventHosts,
        topics,
        attributes,
        speakerName,
        speakerBio,
        speakerCompany,
        isPaidEvent,
        feeAmount,
        feeCurrency,
        feeDescription,
        rsvpOpenTime,
        rsvpCloseTime,
        guestLimit,
        allowGuests,
        createdAt,
        updatedAt,
        meetupEventId,
        meetupEventUrl,
        meetupId,
        syncStatus,
        lastSyncedAt,
        token,
        prizesEnabled,
        raffleExecutedAt,
        prizes,
        talks,
        participants);
  }

  /** Create a copy with a new description (e.g. after curation cleans the prose). */
  public EventDraftRecord withDescription(String description) {
    return new EventDraftRecord(
        id,
        title,
        description,
        startDateTime,
        duration,
        venueId,
        howToFindUs,
        latitude,
        longitude,
        status,
        publishStatus,
        question,
        selfRsvp,
        featuredPhotoId,
        eventHosts,
        topics,
        attributes,
        speakerName,
        speakerBio,
        speakerCompany,
        isPaidEvent,
        feeAmount,
        feeCurrency,
        feeDescription,
        rsvpOpenTime,
        rsvpCloseTime,
        guestLimit,
        allowGuests,
        createdAt,
        updatedAt,
        meetupEventId,
        meetupEventUrl,
        meetupId,
        syncStatus,
        lastSyncedAt,
        token,
        prizesEnabled,
        raffleExecutedAt,
        prizes,
        talks,
        participants);
  }

  /** Create a copy with exported status and Meetup information */
  public EventDraftRecord withExported(String meetupId, String meetupEventUrl, Clock clock) {
    return new EventDraftRecord(
        id,
        title,
        description,
        startDateTime,
        duration,
        venueId,
        howToFindUs,
        latitude,
        longitude,
        EventDraftStatus.PUBLISHED,
        "PUBLISHED",
        question,
        selfRsvp,
        featuredPhotoId,
        eventHosts,
        topics,
        attributes,
        speakerName,
        speakerBio,
        speakerCompany,
        isPaidEvent,
        feeAmount,
        feeCurrency,
        feeDescription,
        rsvpOpenTime,
        rsvpCloseTime,
        guestLimit,
        allowGuests,
        createdAt,
        OffsetDateTime.now(clock),
        meetupId,
        meetupEventUrl,
        meetupId,
        SyncStatus.SYNCED,
        OffsetDateTime.now(clock),
        token,
        prizesEnabled,
        raffleExecutedAt,
        prizes,
        talks,
        participants);
  }

  /** Check if this event is ready to be exported */
  public boolean isReadyToExport() {
    return title != null
        && !title.trim().isEmpty()
        && description != null
        && !description.trim().isEmpty()
        && startDateTime != null
        && status == EventDraftStatus.READY_TO_PUBLISH;
  }

  /** Check if this event has been exported to Meetup */
  public boolean isExported() {
    return status == EventDraftStatus.PUBLISHED && meetupId != null;
  }

  /** Check if raffle has been executed */
  public boolean isRaffleExecuted() {
    return raffleExecutedAt != null;
  }
}
