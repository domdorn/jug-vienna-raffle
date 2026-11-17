package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import static com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi.JdbiTimestampHelper.*;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.jdbi.v3.core.Jdbi;
import org.springframework.stereotype.Repository;

import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkResourceRecord;
import com.dominikdorn.javavienna.portal.port.out.TalkPort;
import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;

@Repository
public class TalkWriteJdbiAdapter implements TalkWritePort, TalkPort {

  private final Jdbi jdbi;
  private final Clock clock;

  public TalkWriteJdbiAdapter(Jdbi jdbi, Clock clock) {
    this.jdbi = jdbi;
    this.clock = clock;
  }

  @Override
  public TalkRecord save(TalkRecord talk, Long eventId) {
    return jdbi.withHandle(
        handle -> {
          Long generatedId =
              handle
                  .createUpdate(
                      """
                INSERT INTO talk (
                    title, description, duration_minutes, order_index,
                    event_id, talk_language, slides_language,
                    created_at, updated_at
                ) VALUES (
                    :title, :description, :durationMinutes, :orderIndex,
                    :eventId, :talkLanguage, :slidesLanguage,
                    :createdAt, :updatedAt
                )
                RETURNING id
                """)
                  .bind("title", talk.title())
                  .bind("description", talk.description())
                  .bind("durationMinutes", talk.durationMinutes())
                  .bind("orderIndex", talk.orderIndex())
                  .bind("eventId", eventId)
                  .bind("talkLanguage", talk.talkLanguage())
                  .bind("slidesLanguage", talk.slidesLanguage())
                  .bind("createdAt", toOffsetDateTime(talk.createdAt(), clock))
                  .bind("updatedAt", toOffsetDateTime(talk.updatedAt(), clock))
                  .executeAndReturnGeneratedKeys("id")
                  .mapTo(Long.class)
                  .one();

          // Save speaker associations
          if (talk.speakerIds() != null && !talk.speakerIds().isEmpty()) {
            var batch =
                handle.prepareBatch(
                    """
                    INSERT INTO talk_speaker (talk_id, speaker_id)
                    VALUES (:talkId, :speakerId)
                    """);

            for (Long speakerId : talk.speakerIds()) {
              batch.bind("talkId", generatedId).bind("speakerId", speakerId).add();
            }
            batch.execute();
          }

          // Save resources
          List<TalkResourceRecord> savedResources = new ArrayList<>();
          if (talk.resources() != null && !talk.resources().isEmpty()) {
            for (TalkResourceRecord resource : talk.resources()) {
              Long resourceId =
                  handle
                      .createUpdate(
                          """
                        INSERT INTO talk_resource (
                            talk_id, resource_type, url, title, order_index,
                            created_at, updated_at
                        ) VALUES (
                            :talkId, :resourceType, :url, :title, :orderIndex,
                            :createdAt, :updatedAt
                        )
                        RETURNING id
                        """)
                      .bind("talkId", generatedId)
                      .bind("resourceType", resource.resourceType().name())
                      .bind("url", resource.url())
                      .bind("title", resource.title())
                      .bind("orderIndex", resource.orderIndex())
                      .bind("createdAt", toOffsetDateTime(resource.createdAt(), clock))
                      .bind("updatedAt", toOffsetDateTime(resource.updatedAt(), clock))
                      .executeAndReturnGeneratedKeys("id")
                      .mapTo(Long.class)
                      .one();

              savedResources.add(resource.withId(resourceId));
            }
          }

          return talk.withId(generatedId).withResources(savedResources, clock);
        });
  }

  @Override
  public TalkRecord update(TalkRecord talk, Long eventId) {
    return jdbi.withHandle(
        handle -> {
          // Update talk
          if (eventId != null) {
            handle
                .createUpdate(
                    """
                    UPDATE talk SET
                        title = :title,
                        description = :description,
                        duration_minutes = :durationMinutes,
                        order_index = :orderIndex,
                        event_id = :eventId,
                        talk_language = :talkLanguage,
                        slides_language = :slidesLanguage,
                        updated_at = :updatedAt
                    WHERE id = :id
                    """)
                .bind("id", talk.id())
                .bind("title", talk.title())
                .bind("description", talk.description())
                .bind("durationMinutes", talk.durationMinutes())
                .bind("orderIndex", talk.orderIndex())
                .bind("eventId", eventId)
                .bind("talkLanguage", talk.talkLanguage())
                .bind("slidesLanguage", talk.slidesLanguage())
                .bind("updatedAt", now(clock))
                .execute();
          } else {
            handle
                .createUpdate(
                    """
                    UPDATE talk SET
                        title = :title,
                        description = :description,
                        duration_minutes = :durationMinutes,
                        order_index = :orderIndex,
                        talk_language = :talkLanguage,
                        slides_language = :slidesLanguage,
                        updated_at = :updatedAt
                    WHERE id = :id
                    """)
                .bind("id", talk.id())
                .bind("title", talk.title())
                .bind("description", talk.description())
                .bind("durationMinutes", talk.durationMinutes())
                .bind("orderIndex", talk.orderIndex())
                .bind("talkLanguage", talk.talkLanguage())
                .bind("slidesLanguage", talk.slidesLanguage())
                .bind("updatedAt", now(clock))
                .execute();
          }

          // Update speakers
          if (talk.speakerIds() != null) {
            // Delete existing
            handle
                .createUpdate("DELETE FROM talk_speaker WHERE talk_id = :talkId")
                .bind("talkId", talk.id())
                .execute();

            // Insert new
            if (!talk.speakerIds().isEmpty()) {
              var batch =
                  handle.prepareBatch(
                      """
                        INSERT INTO talk_speaker (talk_id, speaker_id)
                        VALUES (:talkId, :speakerId)
                        """);

              for (Long speakerId : talk.speakerIds()) {
                batch.bind("talkId", talk.id()).bind("speakerId", speakerId).add();
              }
              batch.execute();
            }
          }

          // Update resources
          if (talk.resources() != null) {
            // Delete existing
            handle
                .createUpdate("DELETE FROM talk_resource WHERE talk_id = :talkId")
                .bind("talkId", talk.id())
                .execute();

            // Insert new
            List<TalkResourceRecord> savedResources = new ArrayList<>();
            for (TalkResourceRecord resource : talk.resources()) {
              Long resourceId =
                  handle
                      .createUpdate(
                          """
                        INSERT INTO talk_resource (
                            talk_id, resource_type, url, title, order_index,
                            created_at, updated_at
                        ) VALUES (
                            :talkId, :resourceType, :url, :title, :orderIndex,
                            :createdAt, :updatedAt
                        )
                        RETURNING id
                        """)
                      .bind("talkId", talk.id())
                      .bind("resourceType", resource.resourceType().name())
                      .bind("url", resource.url())
                      .bind("title", resource.title())
                      .bind("orderIndex", resource.orderIndex())
                      .bind("createdAt", now(clock))
                      .bind("updatedAt", now(clock))
                      .executeAndReturnGeneratedKeys("id")
                      .mapTo(Long.class)
                      .one();

              savedResources.add(resource.withId(resourceId));
            }
            return talk.withUpdatedAt(now(clock).toLocalDateTime()).withResources(savedResources, clock);
          }

          return talk.withUpdatedAt(now(clock).toLocalDateTime());
        });
  }

  @Override
  public boolean deleteById(Long talkId) {
    return jdbi.withHandle(
        handle -> {
          // Delete in order: resources, speakers, then talk
          handle
              .createUpdate("DELETE FROM talk_resource WHERE talk_id = :talkId")
              .bind("talkId", talkId)
              .execute();

          handle
              .createUpdate("DELETE FROM talk_speaker WHERE talk_id = :talkId")
              .bind("talkId", talkId)
              .execute();

          int rowsDeleted =
              handle.createUpdate("DELETE FROM talk WHERE id = :id").bind("id", talkId).execute();

          return rowsDeleted > 0;
        });
  }

  @Override
  public Optional<TalkRecord> findById(Long id) {
    return jdbi.withHandle(
        handle -> {
          // Get talk
          Optional<TalkRecord> talkOpt =
              handle
                  .createQuery(
                      """
                SELECT id, title, description, duration_minutes, order_index,
                       talk_language, slides_language, created_at, updated_at
                FROM talk
                WHERE id = :id
                """)
                  .bind("id", id)
                  .map(
                      (rs, ctx) ->
                          new TalkRecord(
                              rs.getLong("id"),
                              rs.getString("title"),
                              rs.getString("description"),
                              rs.getInt("duration_minutes"),
                              rs.getInt("order_index"),
                              new ArrayList<>(), // will be populated below
                              rs.getString("talk_language"),
                              rs.getString("slides_language"),
                              getTimestamp(rs, "created_at"),
                              getTimestamp(rs, "updated_at"),
                              new ArrayList<>() // will be populated below
                              ))
                  .findOne();

          if (talkOpt.isPresent()) {
            TalkRecord talk = talkOpt.get();

            // Get speaker ids
            List<Long> speakerIds =
                handle
                    .createQuery(
                        """
                    SELECT speaker_id FROM talk_speaker
                    WHERE talk_id = :talkId
                    ORDER BY speaker_id
                    """)
                    .bind("talkId", id)
                    .mapTo(Long.class)
                    .list();

            // Get resources
            List<TalkResourceRecord> resources =
                handle
                    .createQuery(
                        """
                    SELECT id, talk_id, resource_type, url, title, order_index,
                           created_at, updated_at
                    FROM talk_resource
                    WHERE talk_id = :talkId
                    ORDER BY order_index, id
                    """)
                    .bind("talkId", id)
                    .map(
                        (rs, ctx) ->
                            new TalkResourceRecord(
                                rs.getLong("id"),
                                rs.getLong("talk_id"),
                                TalkResourceRecord.ResourceType.valueOf(
                                    rs.getString("resource_type")),
                                rs.getString("url"),
                                rs.getString("title"),
                                rs.getInt("order_index"),
                                getTimestamp(rs, "created_at"),
                                getTimestamp(rs, "updated_at")))
                    .list();

            return Optional.of(
                new TalkRecord(
                    talk.id(),
                    talk.title(),
                    talk.description(),
                    talk.durationMinutes(),
                    talk.orderIndex(),
                    speakerIds,
                    talk.talkLanguage(),
                    talk.slidesLanguage(),
                    talk.createdAt(),
                    talk.updatedAt(),
                    resources));
          }

          return Optional.empty();
        });
  }

  @Override
  public List<TalkRecord> findByEventId(Long eventId) {
    return jdbi.withHandle(
        handle -> {
          List<TalkRecord> talks =
              handle
                  .createQuery(
                      """
                SELECT id, title, description, duration_minutes, order_index,
                       talk_language, slides_language, created_at, updated_at
                FROM talk
                WHERE event_id = :eventId
                ORDER BY order_index, id
                """)
                  .bind("eventId", eventId)
                  .map(
                      (rs, ctx) ->
                          new TalkRecord(
                              rs.getLong("id"),
                              rs.getString("title"),
                              rs.getString("description"),
                              rs.getInt("duration_minutes"),
                              rs.getInt("order_index"),
                              new ArrayList<>(),
                              rs.getString("talk_language"),
                              rs.getString("slides_language"),
                              getTimestamp(rs, "created_at"),
                              getTimestamp(rs, "updated_at"),
                              new ArrayList<>()))
                  .list();

          // Populate speaker ids and resources for each talk
          return talks.stream()
              .map(
                  talk -> {
                    List<Long> speakerIds =
                        handle
                            .createQuery(
                                """
                    SELECT speaker_id FROM talk_speaker
                    WHERE talk_id = :talkId
                    ORDER BY speaker_id
                    """)
                            .bind("talkId", talk.id())
                            .mapTo(Long.class)
                            .list();

                    List<TalkResourceRecord> resources =
                        handle
                            .createQuery(
                                """
                    SELECT id, talk_id, resource_type, url, title, order_index,
                           created_at, updated_at
                    FROM talk_resource
                    WHERE talk_id = :talkId
                    ORDER BY order_index, id
                    """)
                            .bind("talkId", talk.id())
                            .map(
                                (rs, ctx) ->
                                    new TalkResourceRecord(
                                        rs.getLong("id"),
                                        rs.getLong("talk_id"),
                                        TalkResourceRecord.ResourceType.valueOf(
                                            rs.getString("resource_type")),
                                        rs.getString("url"),
                                        rs.getString("title"),
                                        rs.getInt("order_index"),
                                        getTimestamp(rs, "created_at"),
                                        getTimestamp(rs, "updated_at")))
                            .list();

                    return new TalkRecord(
                        talk.id(),
                        talk.title(),
                        talk.description(),
                        talk.durationMinutes(),
                        talk.orderIndex(),
                        speakerIds,
                        talk.talkLanguage(),
                        talk.slidesLanguage(),
                        talk.createdAt(),
                        talk.updatedAt(),
                        resources);
                  })
              .toList();
        });
  }

  @Override
  public List<TalkRecord> findBySpeakerId(Long speakerId) {
    return jdbi.withHandle(
        handle -> {
          List<TalkRecord> talks =
              handle
                  .createQuery(
                      """
                SELECT DISTINCT t.id, t.title, t.description, t.duration_minutes, t.order_index,
                       t.talk_language, t.slides_language, t.created_at, t.updated_at
                FROM talk t
                JOIN talk_speaker ts ON ts.talk_id = t.id
                WHERE ts.speaker_id = :speakerId
                ORDER BY t.created_at DESC
                """)
                  .bind("speakerId", speakerId)
                  .map(
                      (rs, ctx) ->
                          new TalkRecord(
                              rs.getLong("id"),
                              rs.getString("title"),
                              rs.getString("description"),
                              rs.getInt("duration_minutes"),
                              rs.getInt("order_index"),
                              new ArrayList<>(),
                              rs.getString("talk_language"),
                              rs.getString("slides_language"),
                              getTimestamp(rs, "created_at"),
                              getTimestamp(rs, "updated_at"),
                              new ArrayList<>()))
                  .list();

          // Populate speaker ids and resources for each talk
          return talks.stream().map(talk -> findById(talk.id()).orElse(talk)).toList();
        });
  }

  @Override
  public List<TalkRecord> findAll() {
    return jdbi.withHandle(
        handle -> {
          List<TalkRecord> talks =
              handle
                  .createQuery(
                      """
                SELECT id, title, description, duration_minutes, order_index,
                       talk_language, slides_language, created_at, updated_at
                FROM talk
                ORDER BY created_at DESC
                """)
                  .map(
                      (rs, ctx) ->
                          new TalkRecord(
                              rs.getLong("id"),
                              rs.getString("title"),
                              rs.getString("description"),
                              rs.getInt("duration_minutes"),
                              rs.getInt("order_index"),
                              new ArrayList<>(),
                              rs.getString("talk_language"),
                              rs.getString("slides_language"),
                              getTimestamp(rs, "created_at"),
                              getTimestamp(rs, "updated_at"),
                              new ArrayList<>()))
                  .list();

          // Populate speaker ids and resources for each talk
          return talks.stream().map(talk -> findById(talk.id()).orElse(talk)).toList();
        });
  }

  @Override
  public void updateOrderPosition(Long talkId, Integer orderPosition) {
    jdbi.withHandle(
        handle -> {
          handle
              .createUpdate(
                  """
                UPDATE talk SET
                    order_index = :orderPosition,
                    updated_at = :updatedAt
                WHERE id = :id
                """)
              .bind("id", talkId)
              .bind("orderPosition", orderPosition)
              .bind("updatedAt", now(clock))
              .execute();

          return null;
        });
  }

  @Override
  public void assignSpeakers(Long talkId, List<Long> speakerIds) {
    jdbi.useTransaction(
        handle -> {
          // Delete existing
          handle
              .createUpdate("DELETE FROM talk_speaker WHERE talk_id = :talkId")
              .bind("talkId", talkId)
              .execute();

          // Insert new
          if (speakerIds != null && !speakerIds.isEmpty()) {
            var batch =
                handle.prepareBatch(
                    """
                    INSERT INTO talk_speaker (talk_id, speaker_id)
                    VALUES (:talkId, :speakerId)
                    """);

            for (Long speakerId : speakerIds) {
              batch.bind("talkId", talkId).bind("speakerId", speakerId).add();
            }
            batch.execute();
          }

          // Update talk timestamp
          handle
              .createUpdate("UPDATE talk SET updated_at = :updatedAt WHERE id = :id")
              .bind("id", talkId)
              .bind("updatedAt", now(clock))
              .execute();
        });
  }

  @Override
  public List<Long> getSpeakerIds(Long talkId) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT speaker_id FROM talk_speaker
                WHERE talk_id = :talkId
                ORDER BY speaker_id
                """)
                .bind("talkId", talkId)
                .mapTo(Long.class)
                .list());
  }

  @Override
  public Long findEventIdForTalk(Long talkId) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT event_id FROM talk
                WHERE id = :talkId
                """)
                .bind("talkId", talkId)
                .mapTo(Long.class)
                .findOne()
                .orElse(null));
  }

  @Override
  public void reorderTalks(Long eventId, List<Long> talkIds) {
    jdbi.useTransaction(
        handle -> {
          for (int i = 0; i < talkIds.size(); i++) {
            handle
                .createUpdate(
                    """
                    UPDATE talk SET
                        order_index = :orderIndex,
                        updated_at = :updatedAt
                    WHERE id = :id AND event_id = :eventId
                    """)
                .bind("id", talkIds.get(i))
                .bind("eventId", eventId)
                .bind("orderIndex", i)
                .bind("updatedAt", now(clock))
                .execute();
          }
        });
  }

  // Additional methods from TalkPort interface

  @Override
  public List<TalkRecord> findBySpeakerIdsContaining(Long speakerId) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT DISTINCT t.id, t.title, t.description, t.duration_minutes,
                       t.order_index, t.event_id, t.talk_language, t.slides_language,
                       t.created_at, t.updated_at
                FROM talk t
                JOIN talk_speaker ts ON t.id = ts.talk_id
                WHERE ts.speaker_id = :speakerId
                ORDER BY t.created_at DESC
                """)
                .bind("speakerId", speakerId)
                .map(
                    (rs, ctx) -> {
                      Long talkId = rs.getLong("id");

                      // Get all speaker ids for this talk
                      List<Long> speakerIds =
                          handle
                              .createQuery(
                                  """
                        SELECT speaker_id FROM talk_speaker
                        WHERE talk_id = :talkId
                        ORDER BY speaker_id
                        """)
                              .bind("talkId", talkId)
                              .mapTo(Long.class)
                              .list();

                      // Get resources
                      List<TalkResourceRecord> resources =
                          handle
                              .createQuery(
                                  """
                        SELECT id, talk_id, resource_type, url, title, order_index,
                               created_at, updated_at
                        FROM talk_resource
                        WHERE talk_id = :talkId
                        ORDER BY order_index, id
                        """)
                              .bind("talkId", talkId)
                              .map(
                                  (rsResource, ctxResource) ->
                                      new TalkResourceRecord(
                                          rsResource.getLong("id"),
                                          rsResource.getLong("talk_id"),
                                          TalkResourceRecord.ResourceType.valueOf(
                                              rsResource.getString("resource_type")),
                                          rsResource.getString("url"),
                                          rsResource.getString("title"),
                                          rsResource.getInt("order_index"),
                                          getTimestamp(rsResource, "created_at"),
                                          getTimestamp(rsResource, "updated_at")))
                              .list();

                      return new TalkRecord(
                          talkId,
                          rs.getString("title"),
                          rs.getString("description"),
                          rs.getInt("duration_minutes"),
                          rs.getInt("order_index"),
                          speakerIds,
                          rs.getString("talk_language"),
                          rs.getString("slides_language"),
                          getTimestamp(rs, "created_at"),
                          getTimestamp(rs, "updated_at"),
                          resources);
                    })
                .list());
  }

  @Override
  public TalkRecord updateSpeakers(Long talkId, List<Long> speakerIds) {
    // This is the same as assignSpeakers but returns the updated talk
    assignSpeakers(talkId, speakerIds);
    return findById(talkId)
        .orElseThrow(() -> new IllegalArgumentException("Talk not found: " + talkId));
  }

  @Override
  public TalkResourceRecord addResource(Long talkId, TalkResourceRecord resource) {
    return jdbi.withHandle(
        handle -> {
          Long resourceId =
              handle
                  .createUpdate(
                      """
                    INSERT INTO talk_resource (
                        talk_id, resource_type, url, title, order_index,
                        created_at, updated_at
                    ) VALUES (
                        :talkId, :resourceType, :url, :title, :orderIndex,
                        :createdAt, :updatedAt
                    )
                    RETURNING id
                    """)
                  .bind("talkId", talkId)
                  .bind("resourceType", resource.resourceType().name())
                  .bind("url", resource.url())
                  .bind("title", resource.title())
                  .bind("orderIndex", resource.orderIndex())
                  .bind("createdAt", now(clock))
                  .bind("updatedAt", now(clock))
                  .executeAndReturnGeneratedKeys("id")
                  .mapTo(Long.class)
                  .one();

          return resource.withId(resourceId);
        });
  }

  @Override
  public boolean removeResource(Long resourceId) {
    return jdbi.withHandle(
        handle ->
            handle
                    .createUpdate("DELETE FROM talk_resource WHERE id = :id")
                    .bind("id", resourceId)
                    .execute()
                > 0);
  }
}
