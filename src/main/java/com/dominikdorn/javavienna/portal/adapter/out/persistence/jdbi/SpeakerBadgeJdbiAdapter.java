package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.jdbi.v3.core.Jdbi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerBadgeRecord;
import com.dominikdorn.javavienna.portal.port.out.SpeakerBadgePort;

@Repository
public class SpeakerBadgeJdbiAdapter implements SpeakerBadgePort {

  private static final Logger log = LoggerFactory.getLogger(SpeakerBadgeJdbiAdapter.class);
  private final Jdbi jdbi;
  private final Clock clock;

  public SpeakerBadgeJdbiAdapter(Jdbi jdbi, Clock clock) {
    this.jdbi = jdbi;
    this.clock = clock;
  }

  @Override
  public SpeakerBadgeRecord save(SpeakerBadgeRecord badge) {
    log.info("Saving speaker badge: {}", badge.name());

    if (badge.id() != null) {
      // Update existing badge
      return jdbi.withHandle(
          handle -> {
            handle
                .createUpdate(
                    """
                    UPDATE speaker_badge SET
                        name = :name,
                        description = :description,
                        icon_url = :iconUrl,
                        updated_at = :updatedAt
                    WHERE id = :id
                    """)
                .bind("id", badge.id())
                .bind("name", badge.name())
                .bind("description", badge.description())
                .bind("iconUrl", badge.iconUrl())
                .bind("updatedAt", LocalDateTime.now(clock))
                .execute();

            log.info("Successfully updated speaker badge with ID: {}", badge.id());
            return findById(badge.id()).orElseThrow();
          });
    } else {
      // Insert new badge
      return jdbi.withHandle(
          handle -> {
            Long generatedId =
                handle
                    .createUpdate(
                        """
                    INSERT INTO speaker_badge (name, description, icon_url, created_at, updated_at)
                    VALUES (:name, :description, :iconUrl, :createdAt, :updatedAt)
                    RETURNING id
                    """)
                    .bind("name", badge.name())
                    .bind("description", badge.description())
                    .bind("iconUrl", badge.iconUrl())
                    .bind("createdAt", LocalDateTime.now(clock))
                    .bind("updatedAt", LocalDateTime.now(clock))
                    .executeAndReturnGeneratedKeys("id")
                    .mapTo(Long.class)
                    .one();

            log.info("Successfully created speaker badge with ID: {}", generatedId);
            return findById(generatedId).orElseThrow();
          });
    }
  }

  @Override
  public Optional<SpeakerBadgeRecord> findById(Long id) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT id, name, description, icon_url, created_at, updated_at
                FROM speaker_badge
                WHERE id = :id
                """)
                .bind("id", id)
                .map(
                    (rs, ctx) ->
                        new SpeakerBadgeRecord(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("description"),
                            rs.getString("icon_url"),
                            rs.getObject("created_at", LocalDateTime.class),
                            rs.getObject("updated_at", LocalDateTime.class)))
                .findOne());
  }

  @Override
  public List<SpeakerBadgeRecord> findAll() {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT id, name, description, icon_url, created_at, updated_at
                FROM speaker_badge
                ORDER BY name
                """)
                .map(
                    (rs, ctx) ->
                        new SpeakerBadgeRecord(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("description"),
                            rs.getString("icon_url"),
                            rs.getObject("created_at", LocalDateTime.class),
                            rs.getObject("updated_at", LocalDateTime.class)))
                .list());
  }

  @Override
  public Optional<SpeakerBadgeRecord> findByName(String name) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT id, name, description, icon_url, created_at, updated_at
                FROM speaker_badge
                WHERE LOWER(name) = LOWER(:name)
                """)
                .bind("name", name)
                .map(
                    (rs, ctx) ->
                        new SpeakerBadgeRecord(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("description"),
                            rs.getString("icon_url"),
                            rs.getObject("created_at", LocalDateTime.class),
                            rs.getObject("updated_at", LocalDateTime.class)))
                .findOne());
  }

  @Override
  public boolean existsByName(String name) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT COUNT(*) > 0
                FROM speaker_badge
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
                FROM speaker_badge
                WHERE LOWER(name) = LOWER(:name)
                AND id != :excludeId
                """)
                .bind("name", name)
                .bind("excludeId", excludeId)
                .mapTo(Boolean.class)
                .one());
  }

  @Override
  public void deleteById(Long id) {
    log.info("Deleting speaker badge with ID: {}", id);

    jdbi.withHandle(
        handle -> {
          // Check if badge is assigned to any speakers
          Long speakerCount =
              handle
                  .createQuery(
                      """
                SELECT COUNT(*)
                FROM speaker_speaker_badge
                WHERE speaker_badge_id = :badgeId
                """)
                  .bind("badgeId", id)
                  .mapTo(Long.class)
                  .one();

          if (speakerCount > 0) {
            throw new IllegalStateException(
                "Cannot delete badge that is assigned to " + speakerCount + " speakers");
          }

          int rowsDeleted =
              handle
                  .createUpdate("DELETE FROM speaker_badge WHERE id = :id")
                  .bind("id", id)
                  .execute();

          if (rowsDeleted == 0) {
            throw new IllegalArgumentException("Speaker badge not found: " + id);
          }

          log.info("Successfully deleted speaker badge with ID: {}", id);
          return null;
        });
  }

  @Override
  public List<SpeakerBadgeRecord> findBySpeakerId(Long speakerId) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT sb.id, sb.name, sb.description, sb.icon_url, sb.created_at, sb.updated_at
                FROM speaker_badge sb
                JOIN speaker_speaker_badge ssb ON sb.id = ssb.speaker_badge_id
                WHERE ssb.speaker_id = :speakerId
                ORDER BY sb.name
                """)
                .bind("speakerId", speakerId)
                .map(
                    (rs, ctx) ->
                        new SpeakerBadgeRecord(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("description"),
                            rs.getString("icon_url"),
                            rs.getObject("created_at", LocalDateTime.class),
                            rs.getObject("updated_at", LocalDateTime.class)))
                .list());
  }
}
