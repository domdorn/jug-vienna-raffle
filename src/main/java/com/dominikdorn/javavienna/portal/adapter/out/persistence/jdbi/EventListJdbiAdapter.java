package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import java.time.OffsetDateTime;
import java.util.*;

import org.jdbi.v3.core.Jdbi;
import org.springframework.stereotype.Repository;

import com.dominikdorn.javavienna.portal.port.out.EventListQueryPort;

@Repository
public class EventListJdbiAdapter implements EventListQueryPort {

  private final Jdbi jdbi;

  public EventListJdbiAdapter(Jdbi jdbi) {
    this.jdbi = jdbi;
  }

  @Override
  public List<EventListItem> findAllPublishedEventsWithDetails() {
    return findEventsWithDetails(null);
  }

  @Override
  public List<EventListItem> findUpcomingPublishedEventsWithDetails() {
    return findEventsWithDetails(true);
  }

  @Override
  public List<EventListItem> findPastPublishedEventsWithDetails() {
    return findEventsWithDetails(false);
  }

  private List<EventListItem> findEventsWithDetails(Boolean isUpcoming) {
    return jdbi.withHandle(
        handle -> {
          // Build the WHERE clause based on filter
          String whereClause = "WHERE e.status = 'PUBLISHED'";
          if (isUpcoming != null) {
            if (isUpcoming) {
              whereClause += " AND e.start_date_time >= CURRENT_TIMESTAMP";
            } else {
              whereClause += " AND e.start_date_time < CURRENT_TIMESTAMP";
            }
          }

          // First query: Get events with talk count
          Map<Long, EventListItem> eventsById =
              handle
                  .createQuery(
                      """
                SELECT
                    e.id,
                    e.title,
                    e.description,
                    e.start_date_time,
                    e.duration,
                    CASE
                        WHEN e.venue_id IN ('online', 'physical') THEN e.venue_id
                        ELSE 'physical'
                    END as venue_type,
                    e.meetup_event_url,
                    (e.start_date_time >= CURRENT_TIMESTAMP) as is_upcoming,
                    e.prizes_enabled as has_prizes,
                    COUNT(DISTINCT t.id) as talk_count,
                    COUNT(DISTINCT ts.speaker_id) as speaker_count
                FROM event e
                LEFT JOIN talk t ON e.id = t.event_id
                LEFT JOIN talk_speaker ts ON t.id = ts.talk_id
                """
                          + whereClause
                          + """
                GROUP BY e.id, e.title, e.description, e.start_date_time,
                         e.duration, e.venue_id, e.meetup_event_url, e.prizes_enabled
                ORDER BY
                    CASE
                        WHEN e.start_date_time >= CURRENT_TIMESTAMP THEN 0
                        ELSE 1
                    END,
                    CASE
                        WHEN e.start_date_time >= CURRENT_TIMESTAMP THEN e.start_date_time
                        ELSE NULL
                    END ASC,
                    CASE
                        WHEN e.start_date_time < CURRENT_TIMESTAMP THEN e.start_date_time
                        ELSE NULL
                    END DESC
                """)
                  .map(
                      (rs, ctx) -> {
                        Long id = rs.getLong("id");
                        return Map.entry(
                            id,
                            new EventListItem(
                                id,
                                rs.getString("title"),
                                rs.getString("description"),
                                rs.getObject("start_date_time", OffsetDateTime.class),
                                rs.getString("duration"),
                                rs.getString("venue_type"),
                                rs.getString("meetup_event_url"),
                                rs.getBoolean("is_upcoming"),
                                rs.getInt("talk_count"),
                                rs.getInt("speaker_count"),
                                new ArrayList<>(), // Will be filled with speaker names
                                new ArrayList<>(), // Will be filled with talk titles
                                rs.getBoolean("has_prizes")));
                      })
                  .collectToMap(Map.Entry::getKey, Map.Entry::getValue);

          if (eventsById.isEmpty()) {
            return new ArrayList<>();
          }

          // Second query: Get talk titles for all events
          handle
              .createQuery(
                  """
                SELECT
                    t.event_id,
                    t.title
                FROM talk t
                WHERE t.event_id IN (<eventIds>)
                ORDER BY t.event_id, t.title
                """)
              .bindList("eventIds", new ArrayList<>(eventsById.keySet()))
              .map((rs, ctx) -> Map.entry(rs.getLong("event_id"), rs.getString("title")))
              .forEach(
                  entry -> {
                    EventListItem event = eventsById.get(entry.getKey());
                    if (event != null) {
                      event.talkTitles().add(entry.getValue());
                    }
                  });

          // Third query: Get speaker names for all events
          handle
              .createQuery(
                  """
                SELECT DISTINCT
                    t.event_id,
                    s.name as speaker_name
                FROM talk t
                INNER JOIN talk_speaker ts ON t.id = ts.talk_id
                INNER JOIN speaker s ON ts.speaker_id = s.id
                WHERE t.event_id IN (<eventIds>)
                ORDER BY t.event_id, s.name
                """)
              .bindList("eventIds", new ArrayList<>(eventsById.keySet()))
              .map((rs, ctx) -> Map.entry(rs.getLong("event_id"), rs.getString("speaker_name")))
              .forEach(
                  entry -> {
                    EventListItem event = eventsById.get(entry.getKey());
                    if (event != null && !event.speakerNames().contains(entry.getValue())) {
                      event.speakerNames().add(entry.getValue());
                    }
                  });

          return new ArrayList<>(eventsById.values());
        });
  }
}
