package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import com.dominikdorn.javavienna.portal.domain.model.cfp.CfpProposalRecord;
import com.dominikdorn.javavienna.portal.port.out.CfpProposalPort;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.mapper.RowMapper;
import org.jdbi.v3.core.statement.StatementContext;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class CfpProposalJdbiAdapter implements CfpProposalPort {
    
    private final Jdbi jdbi;
    
    public CfpProposalJdbiAdapter(Jdbi jdbi) {
        this.jdbi = jdbi;
    }
    
    @Override
    public CfpProposalRecord save(CfpProposalRecord proposal) {
        if (proposal.id() == null) {
            return insert(proposal);
        } else {
            return update(proposal);
        }
    }
    
    private CfpProposalRecord insert(CfpProposalRecord proposal) {
        return jdbi.withHandle(handle -> 
            handle.createUpdate("""
                INSERT INTO cfp_proposal (
                    cfp_speaker_profile_id, title, abstract, description,
                    duration_minutes, talk_type, difficulty_level, tags,
                    target_audience, prerequisites, speaker_notes,
                    slides_url, repo_url, status, review_notes,
                    reviewed_by, reviewed_at, notification_days_before,
                    created_at, updated_at
                ) VALUES (
                    :cfpSpeakerProfileId, :title, :abstractText, :description,
                    :durationMinutes, :talkType, :difficultyLevel, :tags,
                    :targetAudience, :prerequisites, :speakerNotes,
                    :slidesUrl, :repoUrl, :status, :reviewNotes,
                    :reviewedBy, :reviewedAt, :notificationDaysBefore,
                    :createdAt, :updatedAt
                ) RETURNING *
                """)
                .bind("cfpSpeakerProfileId", proposal.cfpSpeakerProfileId())
                .bind("title", proposal.title())
                .bind("abstractText", proposal.abstractText())
                .bind("description", proposal.description())
                .bind("durationMinutes", proposal.durationMinutes())
                .bind("talkType", proposal.talkType() != null ? proposal.talkType().name() : null)
                .bind("difficultyLevel", proposal.difficultyLevel() != null ? proposal.difficultyLevel().name() : null)
                .bind("tags", proposal.tags())
                .bind("targetAudience", proposal.targetAudience())
                .bind("prerequisites", proposal.prerequisites())
                .bind("speakerNotes", proposal.speakerNotes())
                .bind("slidesUrl", proposal.slidesUrl())
                .bind("repoUrl", proposal.repoUrl())
                .bind("status", proposal.status().name())
                .bind("reviewNotes", proposal.reviewNotes())
                .bind("reviewedBy", proposal.reviewedBy())
                .bind("reviewedAt", proposal.reviewedAt())
                .bind("notificationDaysBefore", proposal.notificationDaysBefore())
                .bind("createdAt", proposal.createdAt())
                .bind("updatedAt", proposal.updatedAt())
                .executeAndReturnGeneratedKeys()
                .map(new CfpProposalMapper())
                .one()
        );
    }
    
    private CfpProposalRecord update(CfpProposalRecord proposal) {
        return jdbi.withHandle(handle ->
            handle.createUpdate("""
                UPDATE cfp_proposal SET
                    cfp_speaker_profile_id = :cfpSpeakerProfileId,
                    title = :title,
                    abstract = :abstractText,
                    description = :description,
                    duration_minutes = :durationMinutes,
                    talk_type = :talkType,
                    difficulty_level = :difficultyLevel,
                    tags = :tags,
                    target_audience = :targetAudience,
                    prerequisites = :prerequisites,
                    speaker_notes = :speakerNotes,
                    slides_url = :slidesUrl,
                    repo_url = :repoUrl,
                    status = :status,
                    review_notes = :reviewNotes,
                    reviewed_by = :reviewedBy,
                    reviewed_at = :reviewedAt,
                    notification_days_before = :notificationDaysBefore,
                    updated_at = :updatedAt,
                    version = version + 1
                WHERE id = :id
                RETURNING *
                """)
                .bind("id", proposal.id())
                .bind("cfpSpeakerProfileId", proposal.cfpSpeakerProfileId())
                .bind("title", proposal.title())
                .bind("abstractText", proposal.abstractText())
                .bind("description", proposal.description())
                .bind("durationMinutes", proposal.durationMinutes())
                .bind("talkType", proposal.talkType() != null ? proposal.talkType().name() : null)
                .bind("difficultyLevel", proposal.difficultyLevel() != null ? proposal.difficultyLevel().name() : null)
                .bind("tags", proposal.tags())
                .bind("targetAudience", proposal.targetAudience())
                .bind("prerequisites", proposal.prerequisites())
                .bind("speakerNotes", proposal.speakerNotes())
                .bind("slidesUrl", proposal.slidesUrl())
                .bind("repoUrl", proposal.repoUrl())
                .bind("status", proposal.status().name())
                .bind("reviewNotes", proposal.reviewNotes())
                .bind("reviewedBy", proposal.reviewedBy())
                .bind("reviewedAt", proposal.reviewedAt())
                .bind("notificationDaysBefore", proposal.notificationDaysBefore())
                .bind("updatedAt", proposal.updatedAt())
                .executeAndReturnGeneratedKeys()
                .map(new CfpProposalMapper())
                .one()
        );
    }
    
    @Override
    public Optional<CfpProposalRecord> findById(Long id) {
        return jdbi.withHandle(handle ->
            handle.createQuery("SELECT * FROM cfp_proposal WHERE id = :id")
                .bind("id", id)
                .map(new CfpProposalMapper())
                .findOne()
        );
    }
    
    @Override
    public List<CfpProposalRecord> findBySpeakerProfileId(Long speakerProfileId) {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT * FROM cfp_proposal 
                WHERE cfp_speaker_profile_id = :speakerProfileId
                ORDER BY created_at DESC
                """)
                .bind("speakerProfileId", speakerProfileId)
                .map(new CfpProposalMapper())
                .list()
        );
    }
    
    @Override
    public List<CfpProposalRecord> findByStatus(CfpProposalRecord.ProposalStatus status) {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT * FROM cfp_proposal 
                WHERE status = :status
                ORDER BY created_at DESC
                """)
                .bind("status", status.name())
                .map(new CfpProposalMapper())
                .list()
        );
    }
    
    @Override
    public List<CfpProposalRecord> findAll() {
        return jdbi.withHandle(handle ->
            handle.createQuery("SELECT * FROM cfp_proposal ORDER BY created_at DESC")
                .map(new CfpProposalMapper())
                .list()
        );
    }
    
    @Override
    public void delete(Long id) {
        jdbi.withHandle(handle ->
            handle.createUpdate("DELETE FROM cfp_proposal WHERE id = :id")
                .bind("id", id)
                .execute()
        );
    }
    
    private static class CfpProposalMapper implements RowMapper<CfpProposalRecord> {
        @Override
        public CfpProposalRecord map(ResultSet rs, StatementContext ctx) throws SQLException {
            String talkTypeStr = rs.getString("talk_type");
            String difficultyStr = rs.getString("difficulty_level");
            String statusStr = rs.getString("status");
            
            return new CfpProposalRecord(
                rs.getLong("id"),
                rs.getLong("cfp_speaker_profile_id"),
                rs.getString("title"),
                rs.getString("abstract"),
                rs.getString("description"),
                rs.getInt("duration_minutes"),
                talkTypeStr != null ? CfpProposalRecord.TalkType.valueOf(talkTypeStr) : null,
                difficultyStr != null ? CfpProposalRecord.DifficultyLevel.valueOf(difficultyStr) : null,
                rs.getString("tags"),
                rs.getString("target_audience"),
                rs.getString("prerequisites"),
                rs.getString("speaker_notes"),
                rs.getString("slides_url"),
                rs.getString("repo_url"),
                CfpProposalRecord.ProposalStatus.valueOf(statusStr),
                rs.getString("review_notes"),
                rs.getString("reviewed_by"),
                rs.getObject("reviewed_at", OffsetDateTime.class),
                rs.getInt("notification_days_before"),
                rs.getObject("created_at", OffsetDateTime.class),
                rs.getObject("updated_at", OffsetDateTime.class)
            );
        }
    }
}