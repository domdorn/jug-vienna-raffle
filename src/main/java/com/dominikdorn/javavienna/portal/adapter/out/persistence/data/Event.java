package com.dominikdorn.javavienna.portal.adapter.out.persistence.data;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA Entity representing an event that can be created locally
 * and later exported to Meetup via GraphQL API
 */
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
@Data
@ToString(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "event")
public class Event extends AbstractEntity {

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
    
    // Meetup synchronization fields
    @Column(name = "meetup_id", unique = true)
    private String meetupId;
    
    @Column(name = "sync_status")
    @Enumerated(EnumType.STRING)
    private SyncStatus syncStatus = SyncStatus.NOT_SYNCED;
    
    @Column(name = "last_synced_at")
    private OffsetDateTime lastSyncedAt;
    
    @Column(columnDefinition = "TEXT")
    private String token;
    
    // Prize/Raffle fields
    @Column(name = "prizes_enabled")
    private Boolean prizesEnabled = false;
    
    @Column(name = "raffle_executed_at")
    private OffsetDateTime raffleExecutedAt;
    
    // Relationships
    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("orderIndex ASC")
    private List<Talk> talks = new ArrayList<>();
    
    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("position ASC")
    private List<Prize> prizes = new ArrayList<>();
    
    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Participant> participants = new ArrayList<>();
    
    public enum SyncStatus {
        NOT_SYNCED,
        SYNCED,
        SYNC_FAILED
    }

    // Metadata
    @ToString.Include
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @Column(name = "meetup_event_url", length = 500)
    private String meetupEventUrl;
    
    /**
     * @deprecated Use startDateTime instead
     */
    @Deprecated
    @Transient
    public OffsetDateTime getDateTime() {
        return startDateTime;
    }
    
    /**
     * @deprecated Use setStartDateTime instead
     */
    @Deprecated
    public void setDateTime(OffsetDateTime dateTime) {
        this.startDateTime = dateTime;
    }
    
    /**
     * @deprecated Use meetupEventUrl instead
     */
    @Deprecated
    @Transient
    public String getEventUrl() {
        return meetupEventUrl;
    }
    
    /**
     * @deprecated Use setMeetupEventUrl instead
     */
    @Deprecated
    public void setEventUrl(String eventUrl) {
        this.meetupEventUrl = eventUrl;
    }
    
    /**
     * @deprecated Use meetupId instead
     */
    @Deprecated
    @Transient
    public String getMeetupEventId() {
        return meetupId;
    }
    
    /**
     * @deprecated Use setMeetupId instead
     */
    @Deprecated
    public void setMeetupEventId(String meetupEventId) {
        this.meetupId = meetupEventId;
    }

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
     * Helper method to check if this event is ready to be exported to Meetup
     */
    public boolean isReadyToExport() {
        return title != null && !title.trim().isEmpty() 
            && description != null && !description.trim().isEmpty()
            && startDateTime != null
            && status == EventDraftRecord.EventDraftStatus.READY_TO_PUBLISH;
    }

    /**
     * Helper method to check if this event has been exported to Meetup
     */
    public boolean isExported() {
        return status == EventDraftRecord.EventDraftStatus.PUBLISHED && meetupId != null;
    }

    /**
     * Mark this event as ready for exporting to Meetup
     */
    public void markReadyToExport() {
        this.status = EventDraftRecord.EventDraftStatus.READY_TO_PUBLISH;
        this.publishStatus = "PUBLISHED"; // Will be exported as public event
        this.updatedAt = OffsetDateTime.now();
    }

    /**
     * Mark this event as exported to Meetup
     */
    public void markAsExported(String meetupId, String meetupEventUrl) {
        this.status = EventDraftRecord.EventDraftStatus.PUBLISHED;
        this.meetupId = meetupId;
        this.meetupEventUrl = meetupEventUrl;
        this.syncStatus = SyncStatus.SYNCED;
        this.lastSyncedAt = OffsetDateTime.now();
        this.updatedAt = OffsetDateTime.now();
    }

    /**
     * Mark this event as failed to export
     */
    public void markExportFailed() {
        this.status = EventDraftRecord.EventDraftStatus.PUBLISH_FAILED;
        this.syncStatus = SyncStatus.SYNC_FAILED;
        this.updatedAt = OffsetDateTime.now();
    }
    
    /**
     * Add a talk to this event
     */
    public void addTalk(Talk talk) {
        talks.add(talk);
        talk.setEvent(this);
    }
    
    /**
     * Remove a talk from this event
     */
    public void removeTalk(Talk talk) {
        talks.remove(talk);
        talk.setEvent(null);
    }
    
    /**
     * Add a prize to this event
     */
    public void addPrize(Prize prize) {
        prizes.add(prize);
        prize.setEvent(this);
        this.prizesEnabled = true;
    }
    
    /**
     * Remove a prize from this event
     */
    public void removePrize(Prize prize) {
        prizes.remove(prize);
        prize.setEvent(null);
        if (prizes.isEmpty()) {
            this.prizesEnabled = false;
        }
    }
    
    /**
     * Check if raffle has been executed
     */
    public boolean isRaffleExecuted() {
        return raffleExecutedAt != null;
    }
    
    /**
     * Mark raffle as executed
     */
    public void markRaffleExecuted() {
        this.raffleExecutedAt = OffsetDateTime.now();
        this.updatedAt = OffsetDateTime.now();
    }
}