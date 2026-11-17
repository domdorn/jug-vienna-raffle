package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.jdbi.v3.core.Jdbi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import com.dominikdorn.javavienna.portal.domain.model.*;

@Repository
public class ParticipantJdbiAdapter {

  private static final Logger log = LoggerFactory.getLogger(ParticipantJdbiAdapter.class);
  private final Jdbi jdbi;
  private final Clock clock;

  public ParticipantJdbiAdapter(Jdbi jdbi, Clock clock) {
    this.jdbi = jdbi;
    this.clock = clock;
  }

  public Optional<ParticipantRecord> findById(Long id) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT p.id, p.member_id, p.event_id, p.rsvp_id,
                       p.is_organizer, p.has_entered_raffle,
                       p.rsvp_status, p.attendance_status, p.source,
                       m.id as m_id, m.meetup_id as m_meetup_id,
                       m.name as m_name, m.email as m_email,
                       m.photo_url as m_photo_url, m.last_updated as m_last_updated,
                       e.id as e_id, e.meetup_id as e_meetup_id,
                       e.title as e_title, e.start_date_time as e_start_date_time
                FROM participant p
                JOIN member m ON p.member_id = m.id
                JOIN event e ON p.event_id = e.id
                WHERE p.id = :id
                """)
                .bind("id", id)
                .map((rs, ctx) -> mapParticipantRecord(rs))
                .findOne());
  }

  public List<ParticipantRecord> findByEventId(Long eventId) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT p.id, p.member_id, p.event_id, p.rsvp_id,
                       p.is_organizer, p.has_entered_raffle,
                       p.rsvp_status, p.attendance_status, p.source,
                       m.id as m_id, m.meetup_id as m_meetup_id,
                       m.name as m_name, m.email as m_email,
                       m.photo_url as m_photo_url, m.last_updated as m_last_updated,
                       e.id as e_id, e.meetup_id as e_meetup_id,
                       e.title as e_title, e.start_date_time as e_start_date_time
                FROM participant p
                JOIN member m ON p.member_id = m.id
                JOIN event e ON p.event_id = e.id
                WHERE p.event_id = :eventId
                ORDER BY m.name
                """)
                .bind("eventId", eventId)
                .map((rs, ctx) -> mapParticipantRecord(rs))
                .list());
  }

  public List<ParticipantRecord> findRaffleEligibleByEventId(Long eventId) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT p.id, p.member_id, p.event_id, p.rsvp_id,
                       p.is_organizer, p.has_entered_raffle,
                       p.rsvp_status, p.attendance_status, p.source,
                       m.id as m_id, m.meetup_id as m_meetup_id,
                       m.name as m_name, m.email as m_email,
                       m.photo_url as m_photo_url, m.last_updated as m_last_updated,
                       e.id as e_id, e.meetup_id as e_meetup_id,
                       e.title as e_title, e.start_date_time as e_start_date_time
                FROM participant p
                JOIN member m ON p.member_id = m.id
                JOIN event e ON p.event_id = e.id
                WHERE p.event_id = :eventId
                AND p.has_entered_raffle = true
                AND p.rsvp_status = 'YES'
                AND p.attendance_status = 'ATTENDED'
                ORDER BY m.name
                """)
                .bind("eventId", eventId)
                .map((rs, ctx) -> mapParticipantRecord(rs))
                .list());
  }

  public ParticipantRecord save(ParticipantRecord participant) {
    if (participant.id() != null) {
      // Update existing participant
      return jdbi.withHandle(
          handle -> {
            handle
                .createUpdate(
                    """
                    UPDATE participant SET
                        is_organizer = :isOrganizer,
                        has_entered_raffle = :hasEnteredRaffle,
                        rsvp_status = :rsvpStatus,
                        attendance_status = :attendanceStatus,
                        source = :source,
                        last_updated = :lastUpdated
                    WHERE id = :id
                    """)
                .bind("id", participant.id())
                .bind("isOrganizer", participant.isOrganizer())
                .bind("hasEnteredRaffle", participant.hasEnteredRaffle())
                .bind("rsvpStatus", participant.rsvpStatus().name())
                .bind("attendanceStatus", participant.attendanceStatus().name())
                .bind("source", participant.source().name())
                .bind("lastUpdated", LocalDateTime.now(clock))
                .execute();

            return findById(participant.id()).orElseThrow();
          });
    } else {
      // Insert new participant
      return jdbi.withHandle(
          handle -> {
            // First check if participant already exists
            Optional<Long> existingId =
                handle
                    .createQuery(
                        """
                    SELECT id FROM participant
                    WHERE event_id = :eventId AND member_id = :memberId
                    """)
                    .bind("eventId", participant.event().id())
                    .bind("memberId", participant.member().id())
                    .mapTo(Long.class)
                    .findOne();

            if (existingId.isPresent()) {
              // Update existing instead of insert
              ParticipantRecord existing = findById(existingId.get()).orElseThrow();
              return save(
                  new ParticipantRecord(
                      existingId.get(),
                      participant.member(),
                      participant.event(),
                      participant.rsvpId(),
                      participant.isOrganizer(),
                      participant.hasEnteredRaffle(),
                      participant.rsvpStatus(),
                      participant.attendanceStatus(),
                      existing.wonPrize(), // preserve existing won prize
                      participant.source()));
            }

            Long generatedId =
                handle
                    .createUpdate(
                        """
                    INSERT INTO participant (
                        event_id, member_id, rsvp_id,
                        is_organizer, has_entered_raffle,
                        rsvp_status, attendance_status, source,
                        last_updated
                    ) VALUES (
                        :eventId, :memberId, :rsvpId,
                        :isOrganizer, :hasEnteredRaffle,
                        :rsvpStatus, :attendanceStatus, :source,
                        :lastUpdated
                    )
                    RETURNING id
                    """)
                    .bind("eventId", participant.event().id())
                    .bind("memberId", participant.member().id())
                    .bind("rsvpId", participant.rsvpId())
                    .bind("isOrganizer", participant.isOrganizer())
                    .bind("hasEnteredRaffle", participant.hasEnteredRaffle())
                    .bind("rsvpStatus", participant.rsvpStatus().name())
                    .bind("attendanceStatus", participant.attendanceStatus().name())
                    .bind("source", participant.source().name())
                    .bind("lastUpdated", LocalDateTime.now(clock))
                    .executeAndReturnGeneratedKeys("id")
                    .mapTo(Long.class)
                    .one();

            return findById(generatedId).orElseThrow();
          });
    }
  }

  public ParticipantRecord markEnteredRaffle(Long participantId) {
    log.info("Marking participant {} as entered raffle", participantId);

    return jdbi.withHandle(
        handle -> {
          handle
              .createUpdate(
                  """
                UPDATE participant SET
                    has_entered_raffle = true,
                    last_updated = :lastUpdated
                WHERE id = :id
                """)
              .bind("id", participantId)
              .bind("lastUpdated", LocalDateTime.now(clock))
              .execute();

          return findById(participantId).orElseThrow();
        });
  }

  public ParticipantRecord markAttendedAndEnteredRaffle(Long participantId) {
    log.info("Marking participant {} as attended and entered raffle", participantId);

    return jdbi.withHandle(
        handle -> {
          handle
              .createUpdate(
                  """
                UPDATE participant SET
                    attendance_status = 'ATTENDED',
                    has_entered_raffle = true,
                    last_updated = :lastUpdated
                WHERE id = :id
                """)
              .bind("id", participantId)
              .bind("lastUpdated", LocalDateTime.now(clock))
              .execute();

          return findById(participantId).orElseThrow();
        });
  }

  public ParticipantRecord markNoShowAndEnteredRaffle(Long participantId) {
    log.info("Marking participant {} as no-show and entered raffle", participantId);

    return jdbi.withHandle(
        handle -> {
          handle
              .createUpdate(
                  """
                UPDATE participant SET
                    attendance_status = 'NO_SHOW',
                    has_entered_raffle = true,
                    last_updated = :lastUpdated
                WHERE id = :id
                """)
              .bind("id", participantId)
              .bind("lastUpdated", LocalDateTime.now(clock))
              .execute();

          return findById(participantId).orElseThrow();
        });
  }

  public ParticipantRecord markNotEnteredRaffle(Long participantId) {
    log.info("Marking participant {} as not entered raffle", participantId);

    return jdbi.withHandle(
        handle -> {
          handle
              .createUpdate(
                  """
                UPDATE participant SET
                    has_entered_raffle = false,
                    last_updated = :lastUpdated
                WHERE id = :id
                """)
              .bind("id", participantId)
              .bind("lastUpdated", LocalDateTime.now(clock))
              .execute();

          return findById(participantId).orElseThrow();
        });
  }

  public ParticipantRecord resetAttendanceStatus(Long participantId) {
    log.info("Resetting attendance status for participant {}", participantId);

    return jdbi.withHandle(
        handle -> {
          handle
              .createUpdate(
                  """
                UPDATE participant SET
                    attendance_status = 'UNKNOWN',
                    last_updated = :lastUpdated
                WHERE id = :id
                """)
              .bind("id", participantId)
              .bind("lastUpdated", LocalDateTime.now(clock))
              .execute();

          return findById(participantId).orElseThrow();
        });
  }

  public void deleteById(Long id) {
    log.info("Deleting participant with ID: {}", id);

    jdbi.withHandle(
        handle -> {
          int rowsDeleted =
              handle
                  .createUpdate("DELETE FROM participant WHERE id = :id")
                  .bind("id", id)
                  .execute();

          if (rowsDeleted == 0) {
            throw new IllegalArgumentException("Participant not found: " + id);
          }

          log.info("Successfully deleted participant with ID: {}", id);
          return null;
        });
  }

  private ParticipantRecord mapParticipantRecord(java.sql.ResultSet rs)
      throws java.sql.SQLException {
    // Map member
    MemberRecord member =
        new MemberRecord(
            rs.getLong("m_id"),
            rs.getString("m_meetup_id"),
            rs.getString("m_name"),
            rs.getString("m_email"),
            rs.getString("m_photo_url"),
            rs.getObject("m_last_updated", OffsetDateTime.class));

    // Map event (simplified)
    EventRecord event =
        EventRecord.simple(
            rs.getLong("e_id"), rs.getString("e_meetup_id"), rs.getString("e_title"));

    // Map participant
    return new ParticipantRecord(
        rs.getLong("id"),
        member,
        event,
        rs.getString("rsvp_id"),
        rs.getBoolean("is_organizer"),
        rs.getBoolean("has_entered_raffle"),
        ParticipantRecord.RsvpStatus.valueOf(rs.getString("rsvp_status")),
        ParticipantRecord.AttendanceStatus.valueOf(rs.getString("attendance_status")),
        null, // wonPrize - loaded separately if needed
        ParticipantRecord.ParticipantSource.valueOf(rs.getString("source")));
  }
}
