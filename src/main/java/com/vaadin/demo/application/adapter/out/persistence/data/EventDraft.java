package com.vaadin.demo.application.adapter.out.persistence.data;

import com.vaadin.demo.application.domain.model.EventDraftRecord;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA Entity representing an event draft that can be created locally
 * and later published to Meetup via GraphQL API
 */
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
@Data
@ToString(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "event_draft")
public class EventDraft extends AbstractEntity {

    // Core event information
    @ToString.Include
    @Column(nullable = false, length = 80)
    private String title;

    @Column(columnDefinition = "TEXT", length = 50000)
    private String description;

    @ToString.Include
    @Column(name = "start_date_time", nullable = false)
    private OffsetDateTime startDateTime;

    @Column(length = 20)
    private String duration = "PT2H"; // Default 2 hours

    // Location information
    @Column(name = "venue_id", length = 50)
    private String venueId;

    @Column(name = "how_to_find_us", length = 1000)
    private String howToFindUs;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    // Event settings
    @ToString.Include
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventDraftRecord.EventDraftStatus status = EventDraftRecord.EventDraftStatus.DRAFT;

    @Column(name = "publish_status", length = 20)
    private String publishStatus = "DRAFT";

    @Column(length = 250)
    private String question;

    @Column(name = "self_rsvp")
    private Boolean selfRsvp = true;

    // Advanced settings
    @Column(name = "featured_photo_id")
    private Integer featuredPhotoId;

    @Column(name = "event_hosts_json", length = 500)
    private String eventHostsJson; // Stored as JSON array string

    @Column(length = 1000)
    private String topicsJson; // Stored as JSON array string

    @Column(length = 1000)
    private String attributesJson; // Stored as JSON array string

    // Speaker information
    @Column(name = "speaker_name", length = 100)
    private String speakerName;

    @Column(name = "speaker_bio", columnDefinition = "TEXT")
    private String speakerBio;

    @Column(name = "speaker_company", length = 100)
    private String speakerCompany;

    // Fee settings (for paid events)
    @Column(name = "is_paid_event")
    private Boolean isPaidEvent = false;

    @Column(name = "fee_amount")
    private Double feeAmount;

    @Column(name = "fee_currency", length = 3)
    private String feeCurrency = "EUR";

    @Column(name = "fee_description", length = 500)
    private String feeDescription;

    // RSVP settings
    @Column(name = "rsvp_open_time")
    private OffsetDateTime rsvpOpenTime;

    @Column(name = "rsvp_close_time")
    private OffsetDateTime rsvpCloseTime;

    @Column(name = "guest_limit")
    private Integer guestLimit;

    @Column(name = "allow_guests")
    private Boolean allowGuests = false;
    
    // Talks relationship
    @OneToMany(mappedBy = "eventDraft", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("orderIndex ASC")
    private List<Talk> talks = new ArrayList<>();

    // Metadata
    @ToString.Include
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @Column(name = "meetup_event_id", length = 50)
    private String meetupEventId;

    @Column(name = "meetup_event_url", length = 500)
    private String meetupEventUrl;

    /**
     * Update the timestamp when the entity is modified
     */
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = OffsetDateTime.now();
    }

    /**
     * Set creation timestamp when entity is first persisted
     */
    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
        updatedAt = OffsetDateTime.now();
    }

    /**
     * Helper method to check if this draft is ready to be published
     */
    public boolean isReadyToPublish() {
        return title != null && !title.trim().isEmpty() 
            && description != null && !description.trim().isEmpty()
            && startDateTime != null
            && status == EventDraftRecord.EventDraftStatus.READY_TO_PUBLISH;
    }

    /**
     * Helper method to check if this draft has been published to Meetup
     */
    public boolean isPublished() {
        return status == EventDraftRecord.EventDraftStatus.PUBLISHED && meetupEventId != null;
    }

    /**
     * Mark this draft as ready for publishing
     */
    public void markReadyToPublish() {
        this.status = EventDraftRecord.EventDraftStatus.READY_TO_PUBLISH;
        this.publishStatus = "PUBLISHED"; // Will be published as public event
        this.updatedAt = OffsetDateTime.now();
    }

    /**
     * Mark this draft as published with Meetup information
     */
    public void markAsPublished(String meetupEventId, String meetupEventUrl) {
        this.status = EventDraftRecord.EventDraftStatus.PUBLISHED;
        this.meetupEventId = meetupEventId;
        this.meetupEventUrl = meetupEventUrl;
        this.updatedAt = OffsetDateTime.now();
    }

    /**
     * Mark this draft as failed to publish
     */
    public void markPublishFailed() {
        this.status = EventDraftRecord.EventDraftStatus.PUBLISH_FAILED;
        this.updatedAt = OffsetDateTime.now();
    }
    
    /**
     * Add a talk to this event
     */
    public void addTalk(Talk talk) {
        talks.add(talk);
        talk.setEventDraft(this);
    }
    
    /**
     * Remove a talk from this event
     */
    public void removeTalk(Talk talk) {
        talks.remove(talk);
        talk.setEventDraft(null);
    }
}