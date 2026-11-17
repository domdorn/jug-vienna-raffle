package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.statement.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.dominikdorn.javavienna.portal.domain.model.MemberFilter;
import com.dominikdorn.javavienna.portal.domain.model.MemberRecord;
import com.dominikdorn.javavienna.portal.port.out.MemberPort;

@Repository
public class MemberJdbiAdapter implements MemberPort {

  private static final Logger log = LoggerFactory.getLogger(MemberJdbiAdapter.class);
  private final Jdbi jdbi;
  private final Clock clock;

  public MemberJdbiAdapter(Jdbi jdbi, Clock clock) {
    this.jdbi = jdbi;
    this.clock = clock;
  }

  @Override
  public Optional<MemberRecord> getMemberById(Long id) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT id, meetup_id, name, email, photo_url, last_updated
                FROM member
                WHERE id = :id
                """)
                .bind("id", id)
                .map(
                    (rs, ctx) ->
                        new MemberRecord(
                            rs.getLong("id"),
                            rs.getString("meetup_id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("photo_url"),
                            rs.getObject("last_updated", OffsetDateTime.class)))
                .findOne());
  }

  @Override
  public Optional<MemberRecord> getMemberByMeetupId(String meetupId) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT id, meetup_id, name, email, photo_url, last_updated
                FROM member
                WHERE meetup_id = :meetupId
                """)
                .bind("meetupId", meetupId)
                .map(
                    (rs, ctx) ->
                        new MemberRecord(
                            rs.getLong("id"),
                            rs.getString("meetup_id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("photo_url"),
                            rs.getObject("last_updated", OffsetDateTime.class)))
                .findOne());
  }

  @Override
  public Page<MemberRecord> getAllMembers(Pageable pageable) {
    return getMembers(pageable, MemberFilter.empty());
  }

  @Override
  public Page<MemberRecord> getMembers(Pageable pageable, MemberFilter filter) {
    return jdbi.withHandle(
        handle -> {
          // Build WHERE clause
          List<String> conditions = new ArrayList<>();
          if (filter.name() != null && !filter.name().isEmpty()) {
            conditions.add("LOWER(name) LIKE LOWER(:namePattern)");
          }
          if (filter.email() != null && !filter.email().isEmpty()) {
            conditions.add("LOWER(email) LIKE LOWER(:emailPattern)");
          }
          if (filter.meetupId() != null && !filter.meetupId().isEmpty()) {
            conditions.add("meetup_id = :meetupId");
          }

          String whereClause =
              conditions.isEmpty() ? "" : " WHERE " + String.join(" AND ", conditions);

          // Count total elements
          String countQuery = "SELECT COUNT(*) FROM member" + whereClause;
          Query countQ = handle.createQuery(countQuery);

          // Bind parameters for count query
          if (filter.name() != null && !filter.name().isEmpty()) {
            countQ.bind("namePattern", "%" + filter.name() + "%");
          }
          if (filter.email() != null && !filter.email().isEmpty()) {
            countQ.bind("emailPattern", "%" + filter.email() + "%");
          }
          if (filter.meetupId() != null && !filter.meetupId().isEmpty()) {
            countQ.bind("meetupId", filter.meetupId());
          }

          long total = countQ.mapTo(Long.class).one();

          // Build ORDER BY clause
          String orderBy = " ORDER BY ";
          if (pageable.getSort().isSorted()) {
            List<String> sortClauses = new ArrayList<>();
            pageable
                .getSort()
                .forEach(
                    order -> {
                      String property = order.getProperty();
                      // Map property names to column names if needed
                      String column =
                          switch (property) {
                            case "meetupId" -> "meetup_id";
                            case "lastUpdated" -> "last_updated";
                            default -> property;
                          };
                      sortClauses.add(column + " " + (order.isAscending() ? "ASC" : "DESC"));
                    });
            orderBy += String.join(", ", sortClauses);
          } else {
            orderBy += "name ASC"; // Default sort
          }

          // Fetch page of data
          String dataQuery =
              "SELECT id, meetup_id, name, email, photo_url, last_updated FROM member"
                  + whereClause
                  + orderBy
                  + " LIMIT :limit OFFSET :offset";

          Query dataQ =
              handle
                  .createQuery(dataQuery)
                  .bind("limit", pageable.getPageSize())
                  .bind("offset", pageable.getOffset());

          // Bind parameters for data query
          if (filter.name() != null && !filter.name().isEmpty()) {
            dataQ.bind("namePattern", "%" + filter.name() + "%");
          }
          if (filter.email() != null && !filter.email().isEmpty()) {
            dataQ.bind("emailPattern", "%" + filter.email() + "%");
          }
          if (filter.meetupId() != null && !filter.meetupId().isEmpty()) {
            dataQ.bind("meetupId", filter.meetupId());
          }

          List<MemberRecord> members =
              dataQ
                  .map(
                      (rs, ctx) ->
                          new MemberRecord(
                              rs.getLong("id"),
                              rs.getString("meetup_id"),
                              rs.getString("name"),
                              rs.getString("email"),
                              rs.getString("photo_url"),
                              rs.getObject("last_updated", OffsetDateTime.class)))
                  .list();

          return new PageImpl<>(members, pageable, total);
        });
  }

  @Override
  public MemberRecord saveMember(MemberRecord member) {
    log.info("Saving member: {}", member.name());

    if (member.id() != null) {
      // Update existing member
      return jdbi.withHandle(
          handle -> {
            handle
                .createUpdate(
                    """
                    UPDATE member SET
                        meetup_id = :meetupId,
                        name = :name,
                        email = :email,
                        photo_url = :photoUrl,
                        last_updated = :lastUpdated
                    WHERE id = :id
                    """)
                .bind("id", member.id())
                .bind("meetupId", member.meetupId())
                .bind("name", member.name())
                .bind("email", member.email())
                .bind("photoUrl", member.photoUrl())
                .bind("lastUpdated", OffsetDateTime.now(clock))
                .execute();

            log.info("Successfully updated member with ID: {}", member.id());
            return getMemberById(member.id()).orElseThrow();
          });
    } else {
      // Insert new member
      return jdbi.withHandle(
          handle -> {
            Long generatedId =
                handle
                    .createUpdate(
                        """
                    INSERT INTO member (meetup_id, name, email, photo_url, last_updated)
                    VALUES (:meetupId, :name, :email, :photoUrl, :lastUpdated)
                    RETURNING id
                    """)
                    .bind("meetupId", member.meetupId())
                    .bind("name", member.name())
                    .bind("email", member.email())
                    .bind("photoUrl", member.photoUrl())
                    .bind("lastUpdated", OffsetDateTime.now(clock))
                    .executeAndReturnGeneratedKeys("id")
                    .mapTo(Long.class)
                    .one();

            log.info("Successfully created member with ID: {}", generatedId);
            return getMemberById(generatedId).orElseThrow();
          });
    }
  }

  @Override
  public void deleteMember(Long id) {
    log.info("Deleting member with ID: {}", id);

    jdbi.withHandle(
        handle -> {
          // Check if member is referenced by participants
          Long participantCount =
              handle
                  .createQuery(
                      """
                SELECT COUNT(*)
                FROM participant
                WHERE member_id = :memberId
                """)
                  .bind("memberId", id)
                  .mapTo(Long.class)
                  .one();

          if (participantCount > 0) {
            throw new IllegalStateException(
                "Cannot delete member that has " + participantCount + " participant records");
          }

          int rowsDeleted =
              handle.createUpdate("DELETE FROM member WHERE id = :id").bind("id", id).execute();

          if (rowsDeleted == 0) {
            throw new IllegalArgumentException("Member not found: " + id);
          }

          log.info("Successfully deleted member with ID: {}", id);
          return null;
        });
  }

  @Override
  public int countMembers() {
    return jdbi.withHandle(
        handle -> handle.createQuery("SELECT COUNT(*) FROM member").mapTo(Integer.class).one());
  }
}
