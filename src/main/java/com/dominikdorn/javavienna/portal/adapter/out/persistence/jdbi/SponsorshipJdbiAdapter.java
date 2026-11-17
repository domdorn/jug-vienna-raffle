package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.jdbi.v3.core.Jdbi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import com.dominikdorn.javavienna.portal.domain.model.SponsorshipRecord;
import com.dominikdorn.javavienna.portal.port.out.SponsorshipPort;

@Repository
public class SponsorshipJdbiAdapter implements SponsorshipPort {

  private static final Logger log = LoggerFactory.getLogger(SponsorshipJdbiAdapter.class);
  private final Jdbi jdbi;
  private final Clock clock;

  public SponsorshipJdbiAdapter(Jdbi jdbi, Clock clock) {
    this.jdbi = jdbi;
    this.clock = clock;
  }

  private Long lookupSponsorshipLevelId(org.jdbi.v3.core.Handle handle, String levelName) {
    if (levelName == null) {
      return null;
    }
    return handle
        .createQuery("SELECT id FROM sponsorship_level WHERE name = :name")
        .bind("name", levelName)
        .mapTo(Long.class)
        .findOne()
        .orElse(null);
  }

  @Override
  public SponsorshipRecord save(SponsorshipRecord sponsorship) {
    log.info("Saving sponsorship for company: {}", sponsorship.companyId());

    if (sponsorship.id() != null) {
      // Update existing sponsorship
      return jdbi.withHandle(
          handle -> {
            Long levelId = lookupSponsorshipLevelId(handle, sponsorship.sponsorshipLevel());

            handle
                .createUpdate(
                    """
                    UPDATE sponsorship SET
                        company_id = :companyId,
                        from_date = :fromDate,
                        to_date = :toDate,
                        sponsorship_level_id = :sponsorshipLevelId,
                        notes = :notes,
                        updated_at = :updatedAt
                    WHERE id = :id
                    """)
                .bind("id", sponsorship.id())
                .bind("companyId", sponsorship.companyId())
                .bind("fromDate", sponsorship.fromDate())
                .bind("toDate", sponsorship.toDate())
                .bind("sponsorshipLevelId", levelId)
                .bind("notes", sponsorship.notes())
                .bind("updatedAt", LocalDateTime.now(clock))
                .execute();

            log.info("Successfully updated sponsorship with ID: {}", sponsorship.id());
            return findById(sponsorship.id()).orElseThrow();
          });
    } else {
      // Insert new sponsorship
      return jdbi.withHandle(
          handle -> {
            Long levelId = lookupSponsorshipLevelId(handle, sponsorship.sponsorshipLevel());

            Long generatedId =
                handle
                    .createUpdate(
                        """
                    INSERT INTO sponsorship (
                        company_id, from_date, to_date,
                        sponsorship_level_id, notes,
                        created_at, updated_at
                    ) VALUES (
                        :companyId, :fromDate, :toDate,
                        :sponsorshipLevelId, :notes,
                        :createdAt, :updatedAt
                    )
                    RETURNING id
                    """)
                    .bind("companyId", sponsorship.companyId())
                    .bind("fromDate", sponsorship.fromDate())
                    .bind("toDate", sponsorship.toDate())
                    .bind("sponsorshipLevelId", levelId)
                    .bind("notes", sponsorship.notes())
                    .bind("createdAt", LocalDateTime.now(clock))
                    .bind("updatedAt", LocalDateTime.now(clock))
                    .executeAndReturnGeneratedKeys("id")
                    .mapTo(Long.class)
                    .one();

            log.info("Successfully created sponsorship with ID: {}", generatedId);
            return findById(generatedId).orElseThrow();
          });
    }
  }

  @Override
  public Optional<SponsorshipRecord> findById(Long id) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT s.id, s.company_id, s.from_date, s.to_date,
                       sl.name as sponsorship_level, s.notes, s.created_at, s.updated_at
                FROM sponsorship s
                LEFT JOIN sponsorship_level sl ON s.sponsorship_level_id = sl.id
                WHERE s.id = :id
                """)
                .bind("id", id)
                .map(
                    (rs, ctx) ->
                        new SponsorshipRecord(
                            rs.getLong("id"),
                            rs.getLong("company_id"),
                            rs.getObject("from_date", LocalDate.class),
                            rs.getObject("to_date", LocalDate.class),
                            rs.getString("sponsorship_level"),
                            rs.getString("notes"),
                            rs.getObject("created_at", LocalDateTime.class),
                            rs.getObject("updated_at", LocalDateTime.class)))
                .findOne());
  }

  @Override
  public List<SponsorshipRecord> findAll() {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT s.id, s.company_id, s.from_date, s.to_date,
                       sl.name as sponsorship_level, s.notes, s.created_at, s.updated_at
                FROM sponsorship s
                LEFT JOIN sponsorship_level sl ON s.sponsorship_level_id = sl.id
                ORDER BY s.from_date DESC, s.company_id
                """)
                .map(
                    (rs, ctx) ->
                        new SponsorshipRecord(
                            rs.getLong("id"),
                            rs.getLong("company_id"),
                            rs.getObject("from_date", LocalDate.class),
                            rs.getObject("to_date", LocalDate.class),
                            rs.getString("sponsorship_level"),
                            rs.getString("notes"),
                            rs.getObject("created_at", LocalDateTime.class),
                            rs.getObject("updated_at", LocalDateTime.class)))
                .list());
  }

  @Override
  public List<SponsorshipRecord> findByCompanyId(Long companyId) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT s.id, s.company_id, s.from_date, s.to_date,
                       sl.name as sponsorship_level, s.notes, s.created_at, s.updated_at
                FROM sponsorship s
                LEFT JOIN sponsorship_level sl ON s.sponsorship_level_id = sl.id
                WHERE s.company_id = :companyId
                ORDER BY s.from_date DESC
                """)
                .bind("companyId", companyId)
                .map(
                    (rs, ctx) ->
                        new SponsorshipRecord(
                            rs.getLong("id"),
                            rs.getLong("company_id"),
                            rs.getObject("from_date", LocalDate.class),
                            rs.getObject("to_date", LocalDate.class),
                            rs.getString("sponsorship_level"),
                            rs.getString("notes"),
                            rs.getObject("created_at", LocalDateTime.class),
                            rs.getObject("updated_at", LocalDateTime.class)))
                .list());
  }

  @Override
  public List<SponsorshipRecord> findActiveByCompanyIdAndDate(Long companyId, LocalDate date) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT s.id, s.company_id, s.from_date, s.to_date,
                       sl.name as sponsorship_level, s.notes, s.created_at, s.updated_at
                FROM sponsorship s
                LEFT JOIN sponsorship_level sl ON s.sponsorship_level_id = sl.id
                WHERE s.company_id = :companyId
                AND s.from_date <= :date
                AND (s.to_date IS NULL OR s.to_date >= :date)
                ORDER BY s.from_date DESC
                """)
                .bind("companyId", companyId)
                .bind("date", date)
                .map(
                    (rs, ctx) ->
                        new SponsorshipRecord(
                            rs.getLong("id"),
                            rs.getLong("company_id"),
                            rs.getObject("from_date", LocalDate.class),
                            rs.getObject("to_date", LocalDate.class),
                            rs.getString("sponsorship_level"),
                            rs.getString("notes"),
                            rs.getObject("created_at", LocalDateTime.class),
                            rs.getObject("updated_at", LocalDateTime.class)))
                .list());
  }

  @Override
  public List<SponsorshipRecord> findCurrentSponsors() {
    LocalDate today = LocalDate.now(clock);
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT s.id, s.company_id, s.from_date, s.to_date,
                       sl.name as sponsorship_level, s.notes, s.created_at, s.updated_at
                FROM sponsorship s
                LEFT JOIN sponsorship_level sl ON s.sponsorship_level_id = sl.id
                WHERE s.from_date <= :today
                AND (s.to_date IS NULL OR s.to_date >= :today)
                ORDER BY s.from_date DESC, s.company_id
                """)
                .bind("today", today)
                .map(
                    (rs, ctx) ->
                        new SponsorshipRecord(
                            rs.getLong("id"),
                            rs.getLong("company_id"),
                            rs.getObject("from_date", LocalDate.class),
                            rs.getObject("to_date", LocalDate.class),
                            rs.getString("sponsorship_level"),
                            rs.getString("notes"),
                            rs.getObject("created_at", LocalDateTime.class),
                            rs.getObject("updated_at", LocalDateTime.class)))
                .list());
  }

  @Override
  public List<SponsorshipRecord> findPastSponsors() {
    LocalDate today = LocalDate.now(clock);
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT s.id, s.company_id, s.from_date, s.to_date,
                       sl.name as sponsorship_level, s.notes, s.created_at, s.updated_at
                FROM sponsorship s
                LEFT JOIN sponsorship_level sl ON s.sponsorship_level_id = sl.id
                WHERE s.to_date IS NOT NULL AND s.to_date < :today
                ORDER BY s.to_date DESC, s.company_id
                """)
                .bind("today", today)
                .map(
                    (rs, ctx) ->
                        new SponsorshipRecord(
                            rs.getLong("id"),
                            rs.getLong("company_id"),
                            rs.getObject("from_date", LocalDate.class),
                            rs.getObject("to_date", LocalDate.class),
                            rs.getString("sponsorship_level"),
                            rs.getString("notes"),
                            rs.getObject("created_at", LocalDateTime.class),
                            rs.getObject("updated_at", LocalDateTime.class)))
                .list());
  }

  @Override
  public List<Long> findAllSponsoredCompanyIds() {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT DISTINCT company_id
                FROM sponsorship
                ORDER BY company_id
                """)
                .mapTo(Long.class)
                .list());
  }

  @Override
  public List<SponsorshipRecord> findActiveOnDate(LocalDate date) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT s.id, s.company_id, s.from_date, s.to_date,
                       sl.name as sponsorship_level, s.notes, s.created_at, s.updated_at
                FROM sponsorship s
                LEFT JOIN sponsorship_level sl ON s.sponsorship_level_id = sl.id
                WHERE s.from_date <= :date
                AND (s.to_date IS NULL OR s.to_date >= :date)
                ORDER BY sl.display_order, s.company_id
                """)
                .bind("date", date)
                .map(
                    (rs, ctx) ->
                        new SponsorshipRecord(
                            rs.getLong("id"),
                            rs.getLong("company_id"),
                            rs.getObject("from_date", LocalDate.class),
                            rs.getObject("to_date", LocalDate.class),
                            rs.getString("sponsorship_level"),
                            rs.getString("notes"),
                            rs.getObject("created_at", LocalDateTime.class),
                            rs.getObject("updated_at", LocalDateTime.class)))
                .list());
  }

  @Override
  public void deleteById(Long id) {
    log.info("Deleting sponsorship with ID: {}", id);

    jdbi.withHandle(
        handle -> {
          int rowsDeleted =
              handle
                  .createUpdate("DELETE FROM sponsorship WHERE id = :id")
                  .bind("id", id)
                  .execute();

          if (rowsDeleted == 0) {
            throw new IllegalArgumentException("Sponsorship not found: " + id);
          }

          log.info("Successfully deleted sponsorship with ID: {}", id);
          return null;
        });
  }
}
