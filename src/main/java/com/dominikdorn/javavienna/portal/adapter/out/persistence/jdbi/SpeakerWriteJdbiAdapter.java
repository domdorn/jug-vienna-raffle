package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import static com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi.JdbiTimestampHelper.*;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.jdbi.v3.core.Jdbi;
import org.springframework.stereotype.Repository;

import com.dominikdorn.javavienna.portal.application.service.DomainEventService;
import com.dominikdorn.javavienna.portal.domain.model.DomainEventRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.port.out.SpeakerPort;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;

@Repository
public class SpeakerWriteJdbiAdapter implements SpeakerWritePort, SpeakerPort {

  private final Jdbi jdbi;
  private final DomainEventService domainEventService;
  private final Clock clock;

  public SpeakerWriteJdbiAdapter(
      Jdbi jdbi, DomainEventService domainEventService, Clock clock) {
    this.jdbi = jdbi;
    this.domainEventService = domainEventService;
    this.clock = clock;
  }

  @Override
  public SpeakerRecord save(SpeakerRecord speaker) {
    return jdbi.withHandle(
        handle -> {
          // Look up image ID from UUID if present
          Long profileImageId = null;
          if (speaker.profileImageUuid() != null) {
            profileImageId =
                handle
                    .createQuery("SELECT id FROM image WHERE uuid = :uuid")
                    .bind("uuid", speaker.profileImageUuid())
                    .mapTo(Long.class)
                    .findOne()
                    .orElse(null);
          }

          Long generatedId =
              handle
                  .createUpdate(
                      """
                INSERT INTO speaker (
                    name, bio, profile_pic_url, profile_image_id,
                    linkedin_url, twitter_handle, github_handle, website_url,
                    active, created_at, updated_at
                ) VALUES (
                    :name, :bio, :profilePicUrl, :profileImageId,
                    :linkedinUrl, :twitterHandle, :githubHandle, :websiteUrl,
                    :active, :createdAt, :updatedAt
                )
                RETURNING id
                """)
                  .bind("name", speaker.name())
                  .bind("bio", speaker.bio())
                  .bind("profilePicUrl", speaker.profilePicUrl())
                  .bind("profileImageId", profileImageId)
                  .bind("linkedinUrl", speaker.linkedinUrl())
                  .bind("twitterHandle", speaker.twitterHandle())
                  .bind("githubHandle", speaker.githubHandle())
                  .bind("websiteUrl", speaker.websiteUrl())
                  .bind("active", speaker.active())
                  .bind("createdAt", toOffsetDateTime(speaker.createdAt(), clock))
                  .bind("updatedAt", toOffsetDateTime(speaker.updatedAt(), clock))
                  .executeAndReturnGeneratedKeys("id")
                  .mapTo(Long.class)
                  .one();

          SpeakerRecord savedSpeaker = speaker.withId(generatedId);

          // Publish domain event
          Map<String, Object> eventData = new java.util.HashMap<>();
          eventData.put("speakerId", generatedId);
          eventData.put("name", speaker.name());
          eventData.put("active", speaker.active());
          if (speaker.profileImageUuid() != null) {
            eventData.put("profileImageUuid", speaker.profileImageUuid().toString());
          }
          domainEventService.publishEvent(
              DomainEventRecord.EventTypes.SPEAKER_CREATED,
              DomainEventRecord.AggregateTypes.SPEAKER,
              generatedId.toString(),
              eventData);

          return savedSpeaker;
        });
  }

  @Override
  public SpeakerRecord update(SpeakerRecord speaker) {
    return jdbi.withHandle(
        handle -> {
          // Look up image ID from UUID if present
          Long profileImageId = null;
          if (speaker.profileImageUuid() != null) {
            profileImageId =
                handle
                    .createQuery("SELECT id FROM image WHERE uuid = :uuid")
                    .bind("uuid", speaker.profileImageUuid())
                    .mapTo(Long.class)
                    .findOne()
                    .orElse(null);
          }

          int rowsUpdated =
              handle
                  .createUpdate(
                      """
                UPDATE speaker SET
                    name = :name,
                    bio = :bio,
                    profile_pic_url = :profilePicUrl,
                    profile_image_id = :profileImageId,
                    linkedin_url = :linkedinUrl,
                    twitter_handle = :twitterHandle,
                    github_handle = :githubHandle,
                    website_url = :websiteUrl,
                    active = :active,
                    updated_at = :updatedAt
                WHERE id = :id
                """)
                  .bind("id", speaker.id())
                  .bind("name", speaker.name())
                  .bind("bio", speaker.bio())
                  .bind("profilePicUrl", speaker.profilePicUrl())
                  .bind("profileImageId", profileImageId)
                  .bind("linkedinUrl", speaker.linkedinUrl())
                  .bind("twitterHandle", speaker.twitterHandle())
                  .bind("githubHandle", speaker.githubHandle())
                  .bind("websiteUrl", speaker.websiteUrl())
                  .bind("active", speaker.active())
                  .bind("updatedAt", now(clock))
                  .execute();

          if (rowsUpdated == 0) {
            throw new IllegalArgumentException("Speaker not found with id: " + speaker.id());
          }

          SpeakerRecord updatedSpeaker = speaker.withUpdatedAt(now(clock).toLocalDateTime());

          // Publish domain event
          // Use a null-tolerant map: Map.of rejects null values, and optional speaker fields
          // (e.g. bio) are legitimately null — building the event with Map.of threw an NPE that
          // aborted every update of a speaker with a null field.
          Map<String, Object> changes = new HashMap<>();
          changes.put("name", speaker.name());
          changes.put("bio", speaker.bio());
          changes.put("active", speaker.active());
          Map<String, Object> eventData = new HashMap<>();
          eventData.put("speakerId", speaker.id());
          eventData.put("name", speaker.name());
          eventData.put("changes", changes);
          domainEventService.publishEvent(
              DomainEventRecord.EventTypes.SPEAKER_UPDATED,
              DomainEventRecord.AggregateTypes.SPEAKER,
              speaker.id().toString(),
              eventData);

          return updatedSpeaker;
        });
  }

  @Override
  public boolean deleteById(Long speakerId) {
    return jdbi.withHandle(
        handle -> {
          // Get speaker data before deletion for the event
          Optional<SpeakerRecord> speaker = findById(speakerId);

          int rowsDeleted =
              handle
                  .createUpdate("DELETE FROM speaker WHERE id = :id")
                  .bind("id", speakerId)
                  .execute();

          if (rowsDeleted > 0 && speaker.isPresent()) {
            // Publish domain event
            Map<String, Object> eventData =
                Map.of("speakerId", speakerId, "name", speaker.get().name());
            domainEventService.publishEvent(
                DomainEventRecord.EventTypes.SPEAKER_DELETED,
                DomainEventRecord.AggregateTypes.SPEAKER,
                speakerId.toString(),
                eventData);
          }

          return rowsDeleted > 0;
        });
  }

  @Override
  public boolean deactivate(Long speakerId) {
    return jdbi.withHandle(
        handle -> {
          // Get speaker data before deactivation
          Optional<SpeakerRecord> speaker = findById(speakerId);

          int rowsUpdated =
              handle
                  .createUpdate(
                      """
                UPDATE speaker
                SET active = false, updated_at = :updatedAt
                WHERE id = :id
                """)
                  .bind("id", speakerId)
                  .bind("updatedAt", now(clock))
                  .execute();

          if (rowsUpdated > 0 && speaker.isPresent()) {
            // Publish domain event
            Map<String, Object> eventData =
                Map.of(
                    "speakerId",
                    speakerId,
                    "name",
                    speaker.get().name(),
                    "previousStatus",
                    speaker.get().active(),
                    "newStatus",
                    false);
            domainEventService.publishEvent(
                DomainEventRecord.EventTypes.SPEAKER_DEACTIVATED,
                DomainEventRecord.AggregateTypes.SPEAKER,
                speakerId.toString(),
                eventData);
          }

          return rowsUpdated > 0;
        });
  }

  @Override
  public Optional<SpeakerRecord> findByName(String name) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT s.id, s.name, s.bio, s.profile_pic_url,
                       img.uuid as profile_image_uuid,
                       s.linkedin_url, s.twitter_handle, s.github_handle, s.website_url,
                       s.active, s.created_at, s.updated_at
                FROM speaker s
                LEFT JOIN image img ON s.profile_image_id = img.id
                WHERE LOWER(s.name) = LOWER(:name)
                """)
                .bind("name", name)
                .map(
                    (rs, ctx) ->
                        new SpeakerRecord(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("bio"),
                            rs.getString("profile_pic_url"),
                            rs.getObject("profile_image_uuid", UUID.class),
                            rs.getString("linkedin_url"),
                            rs.getString("twitter_handle"),
                            rs.getString("github_handle"),
                            rs.getString("website_url"),
                            rs.getBoolean("active"),
                            getTimestamp(rs, "created_at"),
                            getTimestamp(rs, "updated_at")))
                .findOne());
  }

  @Override
  public Optional<SpeakerRecord> findById(Long id) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT s.id, s.name, s.bio, s.profile_pic_url,
                       img.uuid as profile_image_uuid,
                       s.linkedin_url, s.twitter_handle, s.github_handle, s.website_url,
                       s.active, s.created_at, s.updated_at
                FROM speaker s
                LEFT JOIN image img ON s.profile_image_id = img.id
                WHERE s.id = :id
                """)
                .bind("id", id)
                .map(
                    (rs, ctx) ->
                        new SpeakerRecord(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("bio"),
                            rs.getString("profile_pic_url"),
                            rs.getObject("profile_image_uuid", UUID.class),
                            rs.getString("linkedin_url"),
                            rs.getString("twitter_handle"),
                            rs.getString("github_handle"),
                            rs.getString("website_url"),
                            rs.getBoolean("active"),
                            getTimestamp(rs, "created_at"),
                            getTimestamp(rs, "updated_at")))
                .findOne());
  }

  @Override
  public List<SpeakerRecord> findByIds(List<Long> ids) {
    if (ids == null || ids.isEmpty()) {
      return List.of();
    }

    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT s.id, s.name, s.bio, s.profile_pic_url,
                       img.uuid as profile_image_uuid,
                       s.linkedin_url, s.twitter_handle, s.github_handle, s.website_url,
                       s.active, s.created_at, s.updated_at
                FROM speaker s
                LEFT JOIN image img ON s.profile_image_id = img.id
                WHERE s.id IN (<ids>)
                """)
                .bindList("ids", ids)
                .map(
                    (rs, ctx) ->
                        new SpeakerRecord(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("bio"),
                            rs.getString("profile_pic_url"),
                            rs.getObject("profile_image_uuid", UUID.class),
                            rs.getString("linkedin_url"),
                            rs.getString("twitter_handle"),
                            rs.getString("github_handle"),
                            rs.getString("website_url"),
                            rs.getBoolean("active"),
                            getTimestamp(rs, "created_at"),
                            getTimestamp(rs, "updated_at")))
                .list());
  }

  @Override
  public List<SpeakerRecord> findAll() {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT s.id, s.name, s.bio, s.profile_pic_url,
                       img.uuid as profile_image_uuid,
                       s.linkedin_url, s.twitter_handle, s.github_handle, s.website_url,
                       s.active, s.created_at, s.updated_at
                FROM speaker s
                LEFT JOIN image img ON s.profile_image_id = img.id
                ORDER BY s.name
                """)
                .map(
                    (rs, ctx) ->
                        new SpeakerRecord(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("bio"),
                            rs.getString("profile_pic_url"),
                            rs.getObject("profile_image_uuid", UUID.class),
                            rs.getString("linkedin_url"),
                            rs.getString("twitter_handle"),
                            rs.getString("github_handle"),
                            rs.getString("website_url"),
                            rs.getBoolean("active"),
                            getTimestamp(rs, "created_at"),
                            getTimestamp(rs, "updated_at")))
                .list());
  }

  @Override
  public List<SpeakerRecord> findAllActive() {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT s.id, s.name, s.bio, s.profile_pic_url,
                       img.uuid as profile_image_uuid,
                       s.linkedin_url, s.twitter_handle, s.github_handle, s.website_url,
                       s.active, s.created_at, s.updated_at
                FROM speaker s
                LEFT JOIN image img ON s.profile_image_id = img.id
                WHERE s.active = true
                ORDER BY s.name
                """)
                .map(
                    (rs, ctx) ->
                        new SpeakerRecord(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("bio"),
                            rs.getString("profile_pic_url"),
                            rs.getObject("profile_image_uuid", UUID.class),
                            rs.getString("linkedin_url"),
                            rs.getString("twitter_handle"),
                            rs.getString("github_handle"),
                            rs.getString("website_url"),
                            rs.getBoolean("active"),
                            getTimestamp(rs, "created_at"),
                            getTimestamp(rs, "updated_at")))
                .list());
  }

  @Override
  public List<SpeakerRecord> searchActive(String searchTerm) {
    if (searchTerm == null || searchTerm.trim().isEmpty()) {
      return findAllActive();
    }

    String searchPattern = "%" + searchTerm.toLowerCase() + "%";
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT s.id, s.name, s.bio, s.profile_pic_url,
                       img.uuid as profile_image_uuid,
                       s.linkedin_url, s.twitter_handle, s.github_handle, s.website_url,
                       s.active, s.created_at, s.updated_at
                FROM speaker s
                LEFT JOIN image img ON s.profile_image_id = img.id
                WHERE s.active = true
                AND (LOWER(s.name) LIKE :searchPattern OR LOWER(s.bio) LIKE :searchPattern)
                ORDER BY s.name
                """)
                .bind("searchPattern", searchPattern)
                .map(
                    (rs, ctx) ->
                        new SpeakerRecord(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("bio"),
                            rs.getString("profile_pic_url"),
                            rs.getObject("profile_image_uuid", UUID.class),
                            rs.getString("linkedin_url"),
                            rs.getString("twitter_handle"),
                            rs.getString("github_handle"),
                            rs.getString("website_url"),
                            rs.getBoolean("active"),
                            getTimestamp(rs, "created_at"),
                            getTimestamp(rs, "updated_at")))
                .list());
  }

  @Override
  public boolean existsByName(String name) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT COUNT(*) > 0
                FROM speaker
                WHERE LOWER(name) = LOWER(:name)
                """)
                .bind("name", name)
                .mapTo(Boolean.class)
                .one());
  }

  @Override
  public boolean existsByNameAndNotId(String name, Long excludeId) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT COUNT(*) > 0
                FROM speaker
                WHERE LOWER(name) = LOWER(:name)
                AND id != :excludeId
                """)
                .bind("name", name)
                .bind("excludeId", excludeId)
                .mapTo(Boolean.class)
                .one());
  }

  @Override
  public void updateSpeakerBadges(Long speakerId, List<Long> badgeIds) {
    jdbi.useTransaction(
        handle -> {
          // First delete existing speaker badges
          handle
              .createUpdate("DELETE FROM speaker_speaker_badge WHERE speaker_id = :speakerId")
              .bind("speakerId", speakerId)
              .execute();

          // Then insert new badges if any
          if (badgeIds != null && !badgeIds.isEmpty()) {
            var batch =
                handle.prepareBatch(
                    """
                    INSERT INTO speaker_speaker_badge (speaker_id, speaker_badge_id, assigned_date)
                    VALUES (:speakerId, :badgeId, :assignedDate)
                    """);

            OffsetDateTime now = now(clock);
            for (Long badgeId : badgeIds) {
              batch
                  .bind("speakerId", speakerId)
                  .bind("badgeId", badgeId)
                  .bind("assignedDate", LocalDate.now(clock))
                  .add();
            }
            batch.execute();
          }
        });
  }
}
