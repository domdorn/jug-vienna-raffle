package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import com.dominikdorn.javavienna.portal.domain.model.cfp.CfpEventDateRecord;
import com.dominikdorn.javavienna.portal.port.out.CfpEventDatePort;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.mapper.RowMapper;
import org.jdbi.v3.core.statement.StatementContext;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class CfpEventDateJdbiAdapter implements CfpEventDatePort {
    
    private final Jdbi jdbi;
    
    public CfpEventDateJdbiAdapter(Jdbi jdbi) {
        this.jdbi = jdbi;
    }
    
    @Override
    public CfpEventDateRecord save(CfpEventDateRecord eventDate) {
        if (eventDate.id() == null) {
            return insert(eventDate);
        } else {
            return update(eventDate);
        }
    }
    
    private CfpEventDateRecord insert(CfpEventDateRecord eventDate) {
        return jdbi.withHandle(handle -> 
            handle.createUpdate("""
                INSERT INTO cfp_event_date (
                    potential_date, start_time, end_time, venue_name, notes,
                    is_active, is_confirmed, confirmed_event_id,
                    created_at, updated_at
                ) VALUES (
                    :potentialDate, :startTime, :endTime, :venueName, :notes,
                    :isActive, :isConfirmed, :confirmedEventId,
                    :createdAt, :updatedAt
                ) RETURNING *
                """)
                .bind("potentialDate", eventDate.potentialDate())
                .bind("startTime", eventDate.startTime())
                .bind("endTime", eventDate.endTime())
                .bind("venueName", eventDate.venueName())
                .bind("notes", eventDate.notes())
                .bind("isActive", eventDate.isActive())
                .bind("isConfirmed", eventDate.isConfirmed())
                .bind("confirmedEventId", eventDate.confirmedEventId())
                .bind("createdAt", eventDate.createdAt())
                .bind("updatedAt", eventDate.updatedAt())
                .executeAndReturnGeneratedKeys()
                .map(new CfpEventDateMapper())
                .one()
        );
    }
    
    private CfpEventDateRecord update(CfpEventDateRecord eventDate) {
        return jdbi.withHandle(handle ->
            handle.createUpdate("""
                UPDATE cfp_event_date SET
                    potential_date = :potentialDate,
                    start_time = :startTime,
                    end_time = :endTime,
                    venue_name = :venueName,
                    notes = :notes,
                    is_active = :isActive,
                    is_confirmed = :isConfirmed,
                    confirmed_event_id = :confirmedEventId,
                    updated_at = :updatedAt,
                    version = version + 1
                WHERE id = :id
                RETURNING *
                """)
                .bind("id", eventDate.id())
                .bind("potentialDate", eventDate.potentialDate())
                .bind("startTime", eventDate.startTime())
                .bind("endTime", eventDate.endTime())
                .bind("venueName", eventDate.venueName())
                .bind("notes", eventDate.notes())
                .bind("isActive", eventDate.isActive())
                .bind("isConfirmed", eventDate.isConfirmed())
                .bind("confirmedEventId", eventDate.confirmedEventId())
                .bind("updatedAt", eventDate.updatedAt())
                .executeAndReturnGeneratedKeys()
                .map(new CfpEventDateMapper())
                .one()
        );
    }
    
    @Override
    public Optional<CfpEventDateRecord> findById(Long id) {
        return jdbi.withHandle(handle ->
            handle.createQuery("SELECT * FROM cfp_event_date WHERE id = :id")
                .bind("id", id)
                .map(new CfpEventDateMapper())
                .findOne()
        );
    }
    
    @Override
    public Optional<CfpEventDateRecord> findByPotentialDate(LocalDate date) {
        return jdbi.withHandle(handle ->
            handle.createQuery("SELECT * FROM cfp_event_date WHERE potential_date = :date")
                .bind("date", date)
                .map(new CfpEventDateMapper())
                .findOne()
        );
    }
    
    @Override
    public List<CfpEventDateRecord> findAllActive() {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT * FROM cfp_event_date 
                WHERE is_active = true
                ORDER BY potential_date
                """)
                .map(new CfpEventDateMapper())
                .list()
        );
    }
    
    @Override
    public List<CfpEventDateRecord> findAllFuture() {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT * FROM cfp_event_date 
                WHERE potential_date >= CURRENT_DATE
                ORDER BY potential_date
                """)
                .map(new CfpEventDateMapper())
                .list()
        );
    }
    
    @Override
    public List<CfpEventDateRecord> findAll() {
        return jdbi.withHandle(handle ->
            handle.createQuery("SELECT * FROM cfp_event_date ORDER BY potential_date")
                .map(new CfpEventDateMapper())
                .list()
        );
    }
    
    @Override
    public void delete(Long id) {
        jdbi.withHandle(handle ->
            handle.createUpdate("DELETE FROM cfp_event_date WHERE id = :id")
                .bind("id", id)
                .execute()
        );
    }
    
    private static class CfpEventDateMapper implements RowMapper<CfpEventDateRecord> {
        @Override
        public CfpEventDateRecord map(ResultSet rs, StatementContext ctx) throws SQLException {
            return new CfpEventDateRecord(
                rs.getLong("id"),
                rs.getObject("potential_date", LocalDate.class),
                rs.getObject("start_time", LocalTime.class),
                rs.getObject("end_time", LocalTime.class),
                rs.getString("venue_name"),
                rs.getString("notes"),
                rs.getBoolean("is_active"),
                rs.getBoolean("is_confirmed"),
                rs.getObject("confirmed_event_id", Long.class),
                rs.getObject("created_at", OffsetDateTime.class),
                rs.getObject("updated_at", OffsetDateTime.class)
            );
        }
    }
}