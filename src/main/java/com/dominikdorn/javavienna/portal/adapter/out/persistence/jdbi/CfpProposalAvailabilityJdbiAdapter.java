package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.mapper.RowMapper;
import org.jdbi.v3.core.statement.PreparedBatch;
import org.jdbi.v3.core.statement.StatementContext;
import org.springframework.stereotype.Repository;

import com.dominikdorn.javavienna.portal.domain.model.cfp.CfpProposalAvailabilityRecord;
import com.dominikdorn.javavienna.portal.port.out.CfpProposalAvailabilityPort;

@Repository
public class CfpProposalAvailabilityJdbiAdapter implements CfpProposalAvailabilityPort {

  private final Jdbi jdbi;

  public CfpProposalAvailabilityJdbiAdapter(Jdbi jdbi) {
    this.jdbi = jdbi;
  }

  @Override
  public CfpProposalAvailabilityRecord save(CfpProposalAvailabilityRecord availability) {
    return jdbi.withHandle(
        handle ->
            handle
                .createUpdate(
                    """
                INSERT INTO cfp_proposal_availability (
                    cfp_proposal_id, cfp_event_date_id, is_available,
                    availability_notes, created_at
                ) VALUES (
                    :cfpProposalId, :cfpEventDateId, :isAvailable,
                    :availabilityNotes, :createdAt
                )
                ON CONFLICT (cfp_proposal_id, cfp_event_date_id) DO UPDATE SET
                    is_available = EXCLUDED.is_available,
                    availability_notes = EXCLUDED.availability_notes
                RETURNING *
                """)
                .bindBean(availability)
                .executeAndReturnGeneratedKeys()
                .map(new CfpProposalAvailabilityMapper())
                .one());
  }

  @Override
  public List<CfpProposalAvailabilityRecord> saveAll(
      List<CfpProposalAvailabilityRecord> availabilities) {
    return jdbi.withHandle(
        handle -> {
          PreparedBatch batch =
              handle.prepareBatch(
                  """
                INSERT INTO cfp_proposal_availability (
                    cfp_proposal_id, cfp_event_date_id, is_available,
                    availability_notes, created_at
                ) VALUES (
                    :cfpProposalId, :cfpEventDateId, :isAvailable,
                    :availabilityNotes, :createdAt
                )
                ON CONFLICT (cfp_proposal_id, cfp_event_date_id) DO UPDATE SET
                    is_available = EXCLUDED.is_available,
                    availability_notes = EXCLUDED.availability_notes
                """);

          for (CfpProposalAvailabilityRecord availability : availabilities) {
            batch.bindBean(availability).add();
          }

          batch.execute();

          // Return the updated records
          if (!availabilities.isEmpty()) {
            Long proposalId = availabilities.get(0).cfpProposalId();
            return findByProposalId(proposalId);
          }
          return List.of();
        });
  }

  @Override
  public Optional<CfpProposalAvailabilityRecord> findByProposalAndDate(
      Long proposalId, Long eventDateId) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT * FROM cfp_proposal_availability
                WHERE cfp_proposal_id = :proposalId
                AND cfp_event_date_id = :eventDateId
                """)
                .bind("proposalId", proposalId)
                .bind("eventDateId", eventDateId)
                .map(new CfpProposalAvailabilityMapper())
                .findOne());
  }

  @Override
  public List<CfpProposalAvailabilityRecord> findByProposalId(Long proposalId) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT * FROM cfp_proposal_availability
                WHERE cfp_proposal_id = :proposalId
                ORDER BY cfp_event_date_id
                """)
                .bind("proposalId", proposalId)
                .map(new CfpProposalAvailabilityMapper())
                .list());
  }

  @Override
  public List<CfpProposalAvailabilityRecord> findByEventDateId(Long eventDateId) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT * FROM cfp_proposal_availability
                WHERE cfp_event_date_id = :eventDateId
                ORDER BY cfp_proposal_id
                """)
                .bind("eventDateId", eventDateId)
                .map(new CfpProposalAvailabilityMapper())
                .list());
  }

  @Override
  public void deleteByProposalId(Long proposalId) {
    jdbi.withHandle(
        handle ->
            handle
                .createUpdate(
                    "DELETE FROM cfp_proposal_availability WHERE cfp_proposal_id = :proposalId")
                .bind("proposalId", proposalId)
                .execute());
  }

  @Override
  public void deleteByEventDateId(Long eventDateId) {
    jdbi.withHandle(
        handle ->
            handle
                .createUpdate(
                    "DELETE FROM cfp_proposal_availability WHERE cfp_event_date_id = :eventDateId")
                .bind("eventDateId", eventDateId)
                .execute());
  }

  private static class CfpProposalAvailabilityMapper
      implements RowMapper<CfpProposalAvailabilityRecord> {
    @Override
    public CfpProposalAvailabilityRecord map(ResultSet rs, StatementContext ctx)
        throws SQLException {
      return new CfpProposalAvailabilityRecord(
          rs.getLong("id"),
          rs.getLong("cfp_proposal_id"),
          rs.getLong("cfp_event_date_id"),
          rs.getBoolean("is_available"),
          rs.getString("availability_notes"),
          rs.getObject("created_at", OffsetDateTime.class));
    }
  }
}
