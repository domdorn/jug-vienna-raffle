package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import com.dominikdorn.javavienna.portal.domain.model.SponsorshipRecord;
import com.dominikdorn.javavienna.portal.port.out.SponsorshipPort;
import org.jdbi.v3.core.Jdbi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class SponsorshipJdbiAdapter implements SponsorshipPort {
    
    private static final Logger log = LoggerFactory.getLogger(SponsorshipJdbiAdapter.class);
    private final Jdbi jdbi;
    
    public SponsorshipJdbiAdapter(Jdbi jdbi) {
        this.jdbi = jdbi;
    }
    
    @Override
    public SponsorshipRecord save(SponsorshipRecord sponsorship) {
        log.info("Saving sponsorship for company: {}", sponsorship.companyId());
        
        if (sponsorship.id() != null) {
            // Update existing sponsorship
            return jdbi.withHandle(handle -> {
                handle.createUpdate("""
                    UPDATE sponsorship SET
                        company_id = :companyId,
                        from_date = :fromDate,
                        to_date = :toDate,
                        sponsorship_level = :sponsorshipLevel,
                        notes = :notes,
                        updated_at = :updatedAt
                    WHERE id = :id
                    """)
                    .bind("id", sponsorship.id())
                    .bind("companyId", sponsorship.companyId())
                    .bind("fromDate", sponsorship.fromDate())
                    .bind("toDate", sponsorship.toDate())
                    .bind("sponsorshipLevel", sponsorship.sponsorshipLevel())
                    .bind("notes", sponsorship.notes())
                    .bind("updatedAt", LocalDateTime.now())
                    .execute();
                
                log.info("Successfully updated sponsorship with ID: {}", sponsorship.id());
                return findById(sponsorship.id()).orElseThrow();
            });
        } else {
            // Insert new sponsorship
            return jdbi.withHandle(handle -> {
                Long generatedId = handle.createUpdate("""
                    INSERT INTO sponsorship (
                        company_id, from_date, to_date,
                        sponsorship_level, notes,
                        created_at, updated_at
                    ) VALUES (
                        :companyId, :fromDate, :toDate,
                        :sponsorshipLevel, :notes,
                        :createdAt, :updatedAt
                    )
                    RETURNING id
                    """)
                    .bind("companyId", sponsorship.companyId())
                    .bind("fromDate", sponsorship.fromDate())
                    .bind("toDate", sponsorship.toDate())
                    .bind("sponsorshipLevel", sponsorship.sponsorshipLevel())
                    .bind("notes", sponsorship.notes())
                    .bind("createdAt", LocalDateTime.now())
                    .bind("updatedAt", LocalDateTime.now())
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
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, company_id, from_date, to_date,
                       sponsorship_level, notes, created_at, updated_at
                FROM sponsorship
                WHERE id = :id
                """)
                .bind("id", id)
                .map((rs, ctx) -> new SponsorshipRecord(
                    rs.getLong("id"),
                    rs.getLong("company_id"),
                    rs.getObject("from_date", LocalDate.class),
                    rs.getObject("to_date", LocalDate.class),
                    rs.getString("sponsorship_level"),
                    rs.getString("notes"),
                    rs.getObject("created_at", LocalDateTime.class),
                    rs.getObject("updated_at", LocalDateTime.class)
                ))
                .findOne()
        );
    }
    
    @Override
    public List<SponsorshipRecord> findAll() {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, company_id, from_date, to_date,
                       sponsorship_level, notes, created_at, updated_at
                FROM sponsorship
                ORDER BY from_date DESC, company_id
                """)
                .map((rs, ctx) -> new SponsorshipRecord(
                    rs.getLong("id"),
                    rs.getLong("company_id"),
                    rs.getObject("from_date", LocalDate.class),
                    rs.getObject("to_date", LocalDate.class),
                    rs.getString("sponsorship_level"),
                    rs.getString("notes"),
                    rs.getObject("created_at", LocalDateTime.class),
                    rs.getObject("updated_at", LocalDateTime.class)
                ))
                .list()
        );
    }
    
    @Override
    public List<SponsorshipRecord> findByCompanyId(Long companyId) {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, company_id, from_date, to_date,
                       sponsorship_level, notes, created_at, updated_at
                FROM sponsorship
                WHERE company_id = :companyId
                ORDER BY from_date DESC
                """)
                .bind("companyId", companyId)
                .map((rs, ctx) -> new SponsorshipRecord(
                    rs.getLong("id"),
                    rs.getLong("company_id"),
                    rs.getObject("from_date", LocalDate.class),
                    rs.getObject("to_date", LocalDate.class),
                    rs.getString("sponsorship_level"),
                    rs.getString("notes"),
                    rs.getObject("created_at", LocalDateTime.class),
                    rs.getObject("updated_at", LocalDateTime.class)
                ))
                .list()
        );
    }
    
    @Override
    public List<SponsorshipRecord> findActiveByCompanyIdAndDate(Long companyId, LocalDate date) {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, company_id, from_date, to_date,
                       sponsorship_level, notes, created_at, updated_at
                FROM sponsorship
                WHERE company_id = :companyId
                AND from_date <= :date
                AND (to_date IS NULL OR to_date >= :date)
                ORDER BY from_date DESC
                """)
                .bind("companyId", companyId)
                .bind("date", date)
                .map((rs, ctx) -> new SponsorshipRecord(
                    rs.getLong("id"),
                    rs.getLong("company_id"),
                    rs.getObject("from_date", LocalDate.class),
                    rs.getObject("to_date", LocalDate.class),
                    rs.getString("sponsorship_level"),
                    rs.getString("notes"),
                    rs.getObject("created_at", LocalDateTime.class),
                    rs.getObject("updated_at", LocalDateTime.class)
                ))
                .list()
        );
    }
    
    @Override
    public List<SponsorshipRecord> findCurrentSponsors() {
        LocalDate today = LocalDate.now();
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, company_id, from_date, to_date,
                       sponsorship_level, notes, created_at, updated_at
                FROM sponsorship
                WHERE from_date <= :today
                AND (to_date IS NULL OR to_date >= :today)
                ORDER BY from_date DESC, company_id
                """)
                .bind("today", today)
                .map((rs, ctx) -> new SponsorshipRecord(
                    rs.getLong("id"),
                    rs.getLong("company_id"),
                    rs.getObject("from_date", LocalDate.class),
                    rs.getObject("to_date", LocalDate.class),
                    rs.getString("sponsorship_level"),
                    rs.getString("notes"),
                    rs.getObject("created_at", LocalDateTime.class),
                    rs.getObject("updated_at", LocalDateTime.class)
                ))
                .list()
        );
    }
    
    @Override
    public List<SponsorshipRecord> findPastSponsors() {
        LocalDate today = LocalDate.now();
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, company_id, from_date, to_date,
                       sponsorship_level, notes, created_at, updated_at
                FROM sponsorship
                WHERE to_date IS NOT NULL AND to_date < :today
                ORDER BY to_date DESC, company_id
                """)
                .bind("today", today)
                .map((rs, ctx) -> new SponsorshipRecord(
                    rs.getLong("id"),
                    rs.getLong("company_id"),
                    rs.getObject("from_date", LocalDate.class),
                    rs.getObject("to_date", LocalDate.class),
                    rs.getString("sponsorship_level"),
                    rs.getString("notes"),
                    rs.getObject("created_at", LocalDateTime.class),
                    rs.getObject("updated_at", LocalDateTime.class)
                ))
                .list()
        );
    }
    
    @Override
    public List<Long> findAllSponsoredCompanyIds() {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT DISTINCT company_id
                FROM sponsorship
                ORDER BY company_id
                """)
                .mapTo(Long.class)
                .list()
        );
    }
    
    @Override
    public List<SponsorshipRecord> findActiveOnDate(LocalDate date) {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, company_id, from_date, to_date,
                       sponsorship_level, notes, created_at, updated_at
                FROM sponsorship
                WHERE from_date <= :date
                AND (to_date IS NULL OR to_date >= :date)
                ORDER BY sponsorship_level, company_id
                """)
                .bind("date", date)
                .map((rs, ctx) -> new SponsorshipRecord(
                    rs.getLong("id"),
                    rs.getLong("company_id"),
                    rs.getObject("from_date", LocalDate.class),
                    rs.getObject("to_date", LocalDate.class),
                    rs.getString("sponsorship_level"),
                    rs.getString("notes"),
                    rs.getObject("created_at", LocalDateTime.class),
                    rs.getObject("updated_at", LocalDateTime.class)
                ))
                .list()
        );
    }
    
    @Override
    public void deleteById(Long id) {
        log.info("Deleting sponsorship with ID: {}", id);
        
        jdbi.withHandle(handle -> {
            int rowsDeleted = handle.createUpdate("DELETE FROM sponsorship WHERE id = :id")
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