package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.PrizeRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import org.jdbi.v3.core.Jdbi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

@Repository
public class EventDraftJdbiAdapter implements EventDraftPort {
    
    private static final Logger log = LoggerFactory.getLogger(EventDraftJdbiAdapter.class);
    private final Jdbi jdbi;
    
    public EventDraftJdbiAdapter(Jdbi jdbi) {
        this.jdbi = jdbi;
    }
    
    @Override
    public Optional<EventDraftRecord> getEventDraftById(Long id) {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, title, description, start_date_time, duration,
                       venue_id, how_to_find_us, latitude, longitude,
                       status, publish_status, question, self_rsvp,
                       featured_photo_id, event_hosts_json, topics_json, attributes_json,
                       speaker_name, speaker_bio, speaker_company,
                       is_paid_event, fee_amount, fee_currency, fee_description,
                       rsvp_open_time, rsvp_close_time, guest_limit, allow_guests,
                       created_at, updated_at, meetup_event_url,
                       meetup_id, sync_status, last_synced_at, token,
                       prizes_enabled, raffle_executed_at
                FROM event
                WHERE id = :id
                """)
                .bind("id", id)
                .map((rs, ctx) -> mapEventDraftRecord(rs))
                .findOne()
        );
    }
    
    @Override
    public List<EventDraftRecord> getAllEventDrafts() {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, title, description, start_date_time, duration,
                       venue_id, how_to_find_us, latitude, longitude,
                       status, publish_status, question, self_rsvp,
                       featured_photo_id, event_hosts_json, topics_json, attributes_json,
                       speaker_name, speaker_bio, speaker_company,
                       is_paid_event, fee_amount, fee_currency, fee_description,
                       rsvp_open_time, rsvp_close_time, guest_limit, allow_guests,
                       created_at, updated_at, meetup_event_url,
                       meetup_id, sync_status, last_synced_at, token,
                       prizes_enabled, raffle_executed_at
                FROM event
                ORDER BY created_at DESC
                """)
                .map((rs, ctx) -> mapEventDraftRecord(rs))
                .list()
        );
    }
    
    @Override
    public List<EventDraftRecord> getEventDraftsByStatus(EventDraftRecord.EventDraftStatus status) {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, title, description, start_date_time, duration,
                       venue_id, how_to_find_us, latitude, longitude,
                       status, publish_status, question, self_rsvp,
                       featured_photo_id, event_hosts_json, topics_json, attributes_json,
                       speaker_name, speaker_bio, speaker_company,
                       is_paid_event, fee_amount, fee_currency, fee_description,
                       rsvp_open_time, rsvp_close_time, guest_limit, allow_guests,
                       created_at, updated_at, meetup_event_url,
                       meetup_id, sync_status, last_synced_at, token,
                       prizes_enabled, raffle_executed_at
                FROM event
                WHERE status = :status
                ORDER BY created_at DESC
                """)
                .bind("status", status.name())
                .map((rs, ctx) -> mapEventDraftRecord(rs))
                .list()
        );
    }
    
    @Override
    public List<EventDraftRecord> getPublishedEventDrafts() {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, title, description, start_date_time, duration,
                       venue_id, how_to_find_us, latitude, longitude,
                       status, publish_status, question, self_rsvp,
                       featured_photo_id, event_hosts_json, topics_json, attributes_json,
                       speaker_name, speaker_bio, speaker_company,
                       is_paid_event, fee_amount, fee_currency, fee_description,
                       rsvp_open_time, rsvp_close_time, guest_limit, allow_guests,
                       created_at, updated_at, meetup_event_url,
                       meetup_id, sync_status, last_synced_at, token,
                       prizes_enabled, raffle_executed_at
                FROM event
                WHERE status = 'PUBLISHED'
                ORDER BY start_date_time DESC
                """)
                .map((rs, ctx) -> mapEventDraftRecord(rs))
                .list()
        );
    }
    
    @Override
    public List<EventDraftRecord> getUnpublishedEventDrafts() {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, title, description, start_date_time, duration,
                       venue_id, how_to_find_us, latitude, longitude,
                       status, publish_status, question, self_rsvp,
                       featured_photo_id, event_hosts_json, topics_json, attributes_json,
                       speaker_name, speaker_bio, speaker_company,
                       is_paid_event, fee_amount, fee_currency, fee_description,
                       rsvp_open_time, rsvp_close_time, guest_limit, allow_guests,
                       created_at, updated_at, meetup_event_url,
                       meetup_id, sync_status, last_synced_at, token,
                       prizes_enabled, raffle_executed_at
                FROM event
                WHERE status IN ('DRAFT', 'READY_TO_PUBLISH')
                ORDER BY created_at DESC
                """)
                .map((rs, ctx) -> mapEventDraftRecord(rs))
                .list()
        );
    }
    
    @Override
    public Optional<EventDraftRecord> getEventDraftByMeetupEventId(String meetupEventId) {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, title, description, start_date_time, duration,
                       venue_id, how_to_find_us, latitude, longitude,
                       status, publish_status, question, self_rsvp,
                       featured_photo_id, event_hosts_json, topics_json, attributes_json,
                       speaker_name, speaker_bio, speaker_company,
                       is_paid_event, fee_amount, fee_currency, fee_description,
                       rsvp_open_time, rsvp_close_time, guest_limit, allow_guests,
                       created_at, updated_at, meetup_event_url,
                       meetup_id, sync_status, last_synced_at, token,
                       prizes_enabled, raffle_executed_at
                FROM event
                WHERE meetup_id = :meetupEventId
                """)
                .bind("meetupEventId", meetupEventId)
                .map((rs, ctx) -> mapEventDraftRecord(rs))
                .findOne()
        );
    }
    
    @Override
    public List<EventDraftRecord> getUpcomingEvents() {
        OffsetDateTime now = OffsetDateTime.now();
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, title, description, start_date_time, duration,
                       venue_id, how_to_find_us, latitude, longitude,
                       status, publish_status, question, self_rsvp,
                       featured_photo_id, event_hosts_json, topics_json, attributes_json,
                       speaker_name, speaker_bio, speaker_company,
                       is_paid_event, fee_amount, fee_currency, fee_description,
                       rsvp_open_time, rsvp_close_time, guest_limit, allow_guests,
                       created_at, updated_at, meetup_event_url,
                       meetup_id, sync_status, last_synced_at, token,
                       prizes_enabled, raffle_executed_at
                FROM event
                WHERE start_date_time > :now
                ORDER BY start_date_time
                """)
                .bind("now", now)
                .map((rs, ctx) -> mapEventDraftRecord(rs))
                .list()
        );
    }
    
    @Override
    public List<EventDraftRecord> getPastEvents() {
        OffsetDateTime now = OffsetDateTime.now();
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, title, description, start_date_time, duration,
                       venue_id, how_to_find_us, latitude, longitude,
                       status, publish_status, question, self_rsvp,
                       featured_photo_id, event_hosts_json, topics_json, attributes_json,
                       speaker_name, speaker_bio, speaker_company,
                       is_paid_event, fee_amount, fee_currency, fee_description,
                       rsvp_open_time, rsvp_close_time, guest_limit, allow_guests,
                       created_at, updated_at, meetup_event_url,
                       meetup_id, sync_status, last_synced_at, token,
                       prizes_enabled, raffle_executed_at
                FROM event
                WHERE start_date_time <= :now
                ORDER BY start_date_time DESC
                """)
                .bind("now", now)
                .map((rs, ctx) -> mapEventDraftRecord(rs))
                .list()
        );
    }
    
    @Override
    public List<EventDraftRecord> getReadyToPublish() {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, title, description, start_date_time, duration,
                       venue_id, how_to_find_us, latitude, longitude,
                       status, publish_status, question, self_rsvp,
                       featured_photo_id, event_hosts_json, topics_json, attributes_json,
                       speaker_name, speaker_bio, speaker_company,
                       is_paid_event, fee_amount, fee_currency, fee_description,
                       rsvp_open_time, rsvp_close_time, guest_limit, allow_guests,
                       created_at, updated_at, meetup_event_url,
                       meetup_id, sync_status, last_synced_at, token,
                       prizes_enabled, raffle_executed_at
                FROM event
                WHERE status = 'READY_TO_PUBLISH'
                ORDER BY created_at DESC
                """)
                .map((rs, ctx) -> mapEventDraftRecord(rs))
                .list()
        );
    }
    
    @Override
    public List<EventDraftRecord> getFailedToPublish() {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, title, description, start_date_time, duration,
                       venue_id, how_to_find_us, latitude, longitude,
                       status, publish_status, question, self_rsvp,
                       featured_photo_id, event_hosts_json, topics_json, attributes_json,
                       speaker_name, speaker_bio, speaker_company,
                       is_paid_event, fee_amount, fee_currency, fee_description,
                       rsvp_open_time, rsvp_close_time, guest_limit, allow_guests,
                       created_at, updated_at, meetup_event_url,
                       meetup_id, sync_status, last_synced_at, token,
                       prizes_enabled, raffle_executed_at
                FROM event
                WHERE status = 'PUBLISH_FAILED'
                ORDER BY created_at DESC
                """)
                .map((rs, ctx) -> mapEventDraftRecord(rs))
                .list()
        );
    }
    
    @Override
    public List<EventDraftRecord> searchEventDraftsByTitle(String title) {
        String searchPattern = "%" + title.toLowerCase() + "%";
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, title, description, start_date_time, duration,
                       venue_id, how_to_find_us, latitude, longitude,
                       status, publish_status, question, self_rsvp,
                       featured_photo_id, event_hosts_json, topics_json, attributes_json,
                       speaker_name, speaker_bio, speaker_company,
                       is_paid_event, fee_amount, fee_currency, fee_description,
                       rsvp_open_time, rsvp_close_time, guest_limit, allow_guests,
                       created_at, updated_at, meetup_event_url,
                       meetup_id, sync_status, last_synced_at, token,
                       prizes_enabled, raffle_executed_at
                FROM event
                WHERE LOWER(title) LIKE :searchPattern
                ORDER BY start_date_time DESC
                """)
                .bind("searchPattern", searchPattern)
                .map((rs, ctx) -> mapEventDraftRecord(rs))
                .list()
        );
    }
    
    @Override
    public List<EventDraftRecord> getEventDraftsBetween(OffsetDateTime start, OffsetDateTime end) {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, title, description, start_date_time, duration,
                       venue_id, how_to_find_us, latitude, longitude,
                       status, publish_status, question, self_rsvp,
                       featured_photo_id, event_hosts_json, topics_json, attributes_json,
                       speaker_name, speaker_bio, speaker_company,
                       is_paid_event, fee_amount, fee_currency, fee_description,
                       rsvp_open_time, rsvp_close_time, guest_limit, allow_guests,
                       created_at, updated_at, meetup_event_url,
                       meetup_id, sync_status, last_synced_at, token,
                       prizes_enabled, raffle_executed_at
                FROM event
                WHERE start_date_time BETWEEN :start AND :end
                ORDER BY start_date_time
                """)
                .bind("start", start)
                .bind("end", end)
                .map((rs, ctx) -> mapEventDraftRecord(rs))
                .list()
        );
    }
    
    @Override
    public EventDraftRecord saveEventDraft(EventDraftRecord eventDraft) {
        log.info("Saving event draft: {}", eventDraft.title());
        
        if (eventDraft.id() != null) {
            // Update existing event
            return jdbi.withHandle(handle -> {
                handle.createUpdate("""
                    UPDATE event SET
                        title = :title,
                        description = :description,
                        start_date_time = :startDateTime,
                        duration = :duration,
                        venue_id = :venueId,
                        how_to_find_us = :howToFindUs,
                        latitude = :latitude,
                        longitude = :longitude,
                        status = :status,
                        publish_status = :publishStatus,
                        question = :question,
                        self_rsvp = :selfRsvp,
                        featured_photo_id = :featuredPhotoId,
                        event_hosts_json = :eventHostsJson,
                        topics_json = :topicsJson,
                        attributes_json = :attributesJson,
                        speaker_name = :speakerName,
                        speaker_bio = :speakerBio,
                        speaker_company = :speakerCompany,
                        is_paid_event = :isPaidEvent,
                        fee_amount = :feeAmount,
                        fee_currency = :feeCurrency,
                        fee_description = :feeDescription,
                        rsvp_open_time = :rsvpOpenTime,
                        rsvp_close_time = :rsvpCloseTime,
                        guest_limit = :guestLimit,
                        allow_guests = :allowGuests,
                        updated_at = :updatedAt,
                        meetup_event_url = :meetupEventUrl,
                        meetup_id = :meetupId,
                        sync_status = :syncStatus,
                        last_synced_at = :lastSyncedAt,
                        token = :token,
                        prizes_enabled = :prizesEnabled,
                        raffle_executed_at = :raffleExecutedAt
                    WHERE id = :id
                    """)
                    .bind("id", eventDraft.id())
                    .bind("title", eventDraft.title())
                    .bind("description", eventDraft.description())
                    .bind("startDateTime", eventDraft.startDateTime())
                    .bind("duration", eventDraft.duration())
                    .bind("venueId", eventDraft.venueId())
                    .bind("howToFindUs", eventDraft.howToFindUs())
                    .bind("latitude", eventDraft.latitude())
                    .bind("longitude", eventDraft.longitude())
                    .bind("status", eventDraft.status().name())
                    .bind("publishStatus", eventDraft.publishStatus())
                    .bind("question", eventDraft.question())
                    .bind("selfRsvp", eventDraft.selfRsvp())
                    .bind("featuredPhotoId", eventDraft.featuredPhotoId())
                    .bind("eventHostsJson", toJson(eventDraft.eventHosts()))
                    .bind("topicsJson", toJson(eventDraft.topics()))
                    .bind("attributesJson", toJson(eventDraft.attributes()))
                    .bind("speakerName", eventDraft.speakerName())
                    .bind("speakerBio", eventDraft.speakerBio())
                    .bind("speakerCompany", eventDraft.speakerCompany())
                    .bind("isPaidEvent", eventDraft.isPaidEvent())
                    .bind("feeAmount", eventDraft.feeAmount())
                    .bind("feeCurrency", eventDraft.feeCurrency())
                    .bind("feeDescription", eventDraft.feeDescription())
                    .bind("rsvpOpenTime", eventDraft.rsvpOpenTime())
                    .bind("rsvpCloseTime", eventDraft.rsvpCloseTime())
                    .bind("guestLimit", eventDraft.guestLimit())
                    .bind("allowGuests", eventDraft.allowGuests())
                    .bind("updatedAt", LocalDateTime.now())
                    .bind("meetupEventUrl", eventDraft.meetupEventUrl())
                    .bind("meetupId", eventDraft.meetupId())
                    .bind("syncStatus", eventDraft.syncStatus() != null ? eventDraft.syncStatus().name() : null)
                    .bind("lastSyncedAt", eventDraft.lastSyncedAt())
                    .bind("token", eventDraft.token())
                    .bind("prizesEnabled", eventDraft.prizesEnabled())
                    .bind("raffleExecutedAt", eventDraft.raffleExecutedAt())
                    .execute();
                
                log.info("Successfully updated event draft with ID: {}", eventDraft.id());
                return getEventDraftById(eventDraft.id()).orElseThrow();
            });
        } else {
            // Insert new event
            return jdbi.withHandle(handle -> {
                Long generatedId = handle.createUpdate("""
                    INSERT INTO event (
                        title, description, start_date_time, duration,
                        venue_id, how_to_find_us, latitude, longitude,
                        status, publish_status, question, self_rsvp,
                        featured_photo_id, event_hosts_json, topics_json, attributes_json,
                        speaker_name, speaker_bio, speaker_company,
                        is_paid_event, fee_amount, fee_currency, fee_description,
                        rsvp_open_time, rsvp_close_time, guest_limit, allow_guests,
                        created_at, updated_at, meetup_event_url,
                        meetup_id, sync_status, last_synced_at, token,
                        prizes_enabled, raffle_executed_at
                    ) VALUES (
                        :title, :description, :startDateTime, :duration,
                        :venueId, :howToFindUs, :latitude, :longitude,
                        :status, :publishStatus, :question, :selfRsvp,
                        :featuredPhotoId, :eventHostsJson, :topicsJson, :attributesJson,
                        :speakerName, :speakerBio, :speakerCompany,
                        :isPaidEvent, :feeAmount, :feeCurrency, :feeDescription,
                        :rsvpOpenTime, :rsvpCloseTime, :guestLimit, :allowGuests,
                        :createdAt, :updatedAt, :meetupEventUrl,
                        :meetupId, :syncStatus, :lastSyncedAt, :token,
                        :prizesEnabled, :raffleExecutedAt
                    )
                    RETURNING id
                    """)
                    .bind("title", eventDraft.title())
                    .bind("description", eventDraft.description())
                    .bind("startDateTime", eventDraft.startDateTime())
                    .bind("duration", eventDraft.duration())
                    .bind("venueId", eventDraft.venueId())
                    .bind("howToFindUs", eventDraft.howToFindUs())
                    .bind("latitude", eventDraft.latitude())
                    .bind("longitude", eventDraft.longitude())
                    .bind("status", eventDraft.status().name())
                    .bind("publishStatus", eventDraft.publishStatus())
                    .bind("question", eventDraft.question())
                    .bind("selfRsvp", eventDraft.selfRsvp())
                    .bind("featuredPhotoId", eventDraft.featuredPhotoId())
                    .bind("eventHostsJson", toJson(eventDraft.eventHosts()))
                    .bind("topicsJson", toJson(eventDraft.topics()))
                    .bind("attributesJson", toJson(eventDraft.attributes()))
                    .bind("speakerName", eventDraft.speakerName())
                    .bind("speakerBio", eventDraft.speakerBio())
                    .bind("speakerCompany", eventDraft.speakerCompany())
                    .bind("isPaidEvent", eventDraft.isPaidEvent())
                    .bind("feeAmount", eventDraft.feeAmount())
                    .bind("feeCurrency", eventDraft.feeCurrency())
                    .bind("feeDescription", eventDraft.feeDescription())
                    .bind("rsvpOpenTime", eventDraft.rsvpOpenTime())
                    .bind("rsvpCloseTime", eventDraft.rsvpCloseTime())
                    .bind("guestLimit", eventDraft.guestLimit())
                    .bind("allowGuests", eventDraft.allowGuests())
                    .bind("createdAt", LocalDateTime.now())
                    .bind("updatedAt", LocalDateTime.now())
                    .bind("meetupEventUrl", eventDraft.meetupEventUrl())
                    .bind("meetupId", eventDraft.meetupId())
                    .bind("syncStatus", eventDraft.syncStatus() != null ? eventDraft.syncStatus().name() : null)
                    .bind("lastSyncedAt", eventDraft.lastSyncedAt())
                    .bind("token", eventDraft.token())
                    .bind("prizesEnabled", eventDraft.prizesEnabled())
                    .bind("raffleExecutedAt", eventDraft.raffleExecutedAt())
                    .executeAndReturnGeneratedKeys("id")
                    .mapTo(Long.class)
                    .one();
                
                log.info("Successfully created event draft with ID: {}", generatedId);
                return getEventDraftById(generatedId).orElseThrow();
            });
        }
    }
    
    @Override
    public void deleteEventDraft(Long id) {
        log.info("Deleting event draft with ID: {}", id);
        
        jdbi.withHandle(handle -> {
            int rowsDeleted = handle.createUpdate("DELETE FROM event WHERE id = :id")
                .bind("id", id)
                .execute();
            
            if (rowsDeleted == 0) {
                throw new IllegalArgumentException("Event draft not found: " + id);
            }
            
            log.info("Successfully deleted event draft with ID: {}", id);
            return null;
        });
    }
    
    @Override
    public EventDraftRecord markReadyToPublish(Long id) {
        log.info("Marking event draft {} as ready to publish", id);
        
        return jdbi.withHandle(handle -> {
            int rowsUpdated = handle.createUpdate("""
                UPDATE event SET
                    status = 'READY_TO_PUBLISH',
                    updated_at = :updatedAt
                WHERE id = :id
                """)
                .bind("id", id)
                .bind("updatedAt", LocalDateTime.now())
                .execute();
            
            if (rowsUpdated == 0) {
                throw new IllegalArgumentException("Event draft not found: " + id);
            }
            
            log.info("Successfully marked event draft {} as ready to publish", id);
            return getEventDraftById(id).orElseThrow();
        });
    }
    
    @Override
    public EventDraftRecord markAsPublished(Long id, String meetupEventId, String meetupEventUrl) {
        log.info("Marking event draft {} as published with Meetup ID: {}", id, meetupEventId);
        
        return jdbi.withHandle(handle -> {
            int rowsUpdated = handle.createUpdate("""
                UPDATE event SET
                    status = 'PUBLISHED',
                    meetup_id = :meetupEventId,
                    meetup_event_url = :meetupEventUrl,
                    updated_at = :updatedAt
                WHERE id = :id
                """)
                .bind("id", id)
                .bind("meetupEventId", meetupEventId)
                .bind("meetupEventUrl", meetupEventUrl)
                .bind("updatedAt", LocalDateTime.now())
                .execute();
            
            if (rowsUpdated == 0) {
                throw new IllegalArgumentException("Event draft not found: " + id);
            }
            
            log.info("Successfully marked event draft {} as published", id);
            return getEventDraftById(id).orElseThrow();
        });
    }
    
    @Override
    public EventDraftRecord markPublishFailed(Long id) {
        log.info("Marking event draft {} as failed to publish", id);
        
        return jdbi.withHandle(handle -> {
            int rowsUpdated = handle.createUpdate("""
                UPDATE event SET
                    status = 'PUBLISH_FAILED',
                    updated_at = :updatedAt
                WHERE id = :id
                """)
                .bind("id", id)
                .bind("updatedAt", LocalDateTime.now())
                .execute();
            
            if (rowsUpdated == 0) {
                throw new IllegalArgumentException("Event draft not found: " + id);
            }
            
            log.info("Successfully marked event draft {} as failed to publish", id);
            return getEventDraftById(id).orElseThrow();
        });
    }
    
    @Override
    public boolean existsByTitleAndStartDateTime(String title, OffsetDateTime startDateTime) {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT COUNT(*) > 0
                FROM event
                WHERE title = :title
                AND start_date_time = :startDateTime
                """)
                .bind("title", title)
                .bind("startDateTime", startDateTime)
                .mapTo(Boolean.class)
                .one()
        );
    }
    
    @Override
    public long countByStatus(EventDraftRecord.EventDraftStatus status) {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT COUNT(*)
                FROM event
                WHERE status = :status
                """)
                .bind("status", status.name())
                .mapTo(Long.class)
                .one()
        );
    }
    
    @Override
    public List<EventDraftRecord> getRecentlyUpdated(int days) {
        OffsetDateTime since = OffsetDateTime.now().minusDays(days);
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, title, description, start_date_time, duration,
                       venue_id, how_to_find_us, latitude, longitude,
                       status, publish_status, question, self_rsvp,
                       featured_photo_id, event_hosts_json, topics_json, attributes_json,
                       speaker_name, speaker_bio, speaker_company,
                       is_paid_event, fee_amount, fee_currency, fee_description,
                       rsvp_open_time, rsvp_close_time, guest_limit, allow_guests,
                       created_at, updated_at, meetup_event_url,
                       meetup_id, sync_status, last_synced_at, token,
                       prizes_enabled, raffle_executed_at
                FROM event
                WHERE updated_at >= :since
                ORDER BY updated_at DESC
                """)
                .bind("since", since)
                .map((rs, ctx) -> mapEventDraftRecord(rs))
                .list()
        );
    }
    
    private EventDraftRecord mapEventDraftRecord(java.sql.ResultSet rs) throws java.sql.SQLException {
        return new EventDraftRecord(
            rs.getLong("id"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getObject("start_date_time", OffsetDateTime.class),
            rs.getString("duration"),
            rs.getString("venue_id"),
            rs.getString("how_to_find_us"),
            rs.getObject("latitude", Double.class),
            rs.getObject("longitude", Double.class),
            EventDraftRecord.EventDraftStatus.valueOf(rs.getString("status")),
            rs.getString("publish_status"),
            rs.getString("question"),
            rs.getObject("self_rsvp", Boolean.class),
            rs.getObject("featured_photo_id", Integer.class),
            parseIntegerListFromJson(rs.getString("event_hosts_json")),
            parseStringListFromJson(rs.getString("topics_json")),
            parseStringListFromJson(rs.getString("attributes_json")),
            rs.getString("speaker_name"),
            rs.getString("speaker_bio"),
            rs.getString("speaker_company"),
            rs.getObject("is_paid_event", Boolean.class),
            rs.getObject("fee_amount", Double.class),
            rs.getString("fee_currency"),
            rs.getString("fee_description"),
            rs.getObject("rsvp_open_time", OffsetDateTime.class),
            rs.getObject("rsvp_close_time", OffsetDateTime.class),
            rs.getObject("guest_limit", Integer.class),
            rs.getObject("allow_guests", Boolean.class),
            rs.getObject("created_at", OffsetDateTime.class),
            rs.getObject("updated_at", OffsetDateTime.class),
            null, // meetup_event_id - not in database, using meetup_id for synchronization
            rs.getString("meetup_event_url"),
            rs.getString("meetup_id"),
            rs.getString("sync_status") != null ? EventDraftRecord.SyncStatus.valueOf(rs.getString("sync_status")) : null,
            rs.getObject("last_synced_at", OffsetDateTime.class),
            rs.getString("token"),
            rs.getObject("prizes_enabled", Boolean.class),
            rs.getObject("raffle_executed_at", OffsetDateTime.class),
            new ArrayList<>(), // prizes - loaded separately if needed
            new ArrayList<>(), // talks - loaded separately if needed
            new ArrayList<>()  // participants - loaded separately if needed
        );
    }
    
    private List<Integer> parseIntegerListFromJson(String json) {
        if (json == null || json.isEmpty()) return new ArrayList<>();
        try {
            // Simple JSON parsing for array of integers: "[1,2,3]"
            String trimmed = json.trim();
            if (!trimmed.startsWith("[") || !trimmed.endsWith("]")) return new ArrayList<>();
            
            trimmed = trimmed.substring(1, trimmed.length() - 1).trim();
            if (trimmed.isEmpty()) return new ArrayList<>();
            
            String[] parts = trimmed.split(",");
            List<Integer> result = new ArrayList<>();
            for (String part : parts) {
                result.add(Integer.parseInt(part.trim()));
            }
            return result;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
    
    private List<String> parseStringListFromJson(String json) {
        if (json == null || json.isEmpty()) return new ArrayList<>();
        try {
            // Simple JSON parsing for array of strings: "[\"a\",\"b\",\"c\"]"
            String trimmed = json.trim();
            if (!trimmed.startsWith("[") || !trimmed.endsWith("]")) return new ArrayList<>();
            
            trimmed = trimmed.substring(1, trimmed.length() - 1).trim();
            if (trimmed.isEmpty()) return new ArrayList<>();
            
            List<String> result = new ArrayList<>();
            boolean inQuote = false;
            StringBuilder current = new StringBuilder();
            
            for (int i = 0; i < trimmed.length(); i++) {
                char c = trimmed.charAt(i);
                if (c == '"' && (i == 0 || trimmed.charAt(i-1) != '\\')) {
                    inQuote = !inQuote;
                } else if (c == ',' && !inQuote) {
                    String value = current.toString().trim();
                    if (value.startsWith("\"") && value.endsWith("\"")) {
                        value = value.substring(1, value.length() - 1);
                    }
                    result.add(value);
                    current = new StringBuilder();
                } else {
                    current.append(c);
                }
            }
            
            // Add last item
            if (current.length() > 0) {
                String value = current.toString().trim();
                if (value.startsWith("\"") && value.endsWith("\"")) {
                    value = value.substring(1, value.length() - 1);
                }
                result.add(value);
            }
            
            return result;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
    
    private String toJson(List<?> list) {
        if (list == null || list.isEmpty()) return null;
        
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) json.append(",");
            
            Object item = list.get(i);
            if (item instanceof String) {
                json.append("\"").append(item).append("\"");
            } else {
                json.append(item);
            }
        }
        json.append("]");
        
        return json.toString();
    }
}