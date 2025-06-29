package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import com.dominikdorn.javavienna.portal.domain.model.cfp.CfpSpeakerProfileRecord;
import com.dominikdorn.javavienna.portal.port.out.CfpSpeakerProfilePort;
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
public class CfpSpeakerProfileJdbiAdapter implements CfpSpeakerProfilePort {
    
    private final Jdbi jdbi;
    
    public CfpSpeakerProfileJdbiAdapter(Jdbi jdbi) {
        this.jdbi = jdbi;
    }
    
    @Override
    public CfpSpeakerProfileRecord save(CfpSpeakerProfileRecord profile) {
        if (profile.id() == null) {
            return insert(profile);
        } else {
            return update(profile);
        }
    }
    
    private CfpSpeakerProfileRecord insert(CfpSpeakerProfileRecord profile) {
        return jdbi.withHandle(handle -> 
            handle.createUpdate("""
                INSERT INTO cfp_speaker_profile (
                    user_id, name, email, bio, github_handle, linkedin_url, 
                    twitter_handle, profile_pic_url, speaker_id,
                    created_at, updated_at
                ) VALUES (
                    :userId, :name, :email, :bio, :githubHandle, :linkedinUrl,
                    :twitterHandle, :profilePicUrl, :speakerId,
                    :createdAt, :updatedAt
                ) RETURNING *
                """)
                .bind("userId", profile.userId())
                .bind("name", profile.name())
                .bind("email", profile.email())
                .bind("bio", profile.bio())
                .bind("githubHandle", profile.githubHandle())
                .bind("linkedinUrl", profile.linkedinUrl())
                .bind("twitterHandle", profile.twitterHandle())
                .bind("profilePicUrl", profile.profilePicUrl())
                .bind("speakerId", profile.speakerId())
                .bind("createdAt", profile.createdAt())
                .bind("updatedAt", profile.updatedAt())
                .executeAndReturnGeneratedKeys()
                .map(new CfpSpeakerProfileMapper())
                .one()
        );
    }
    
    private CfpSpeakerProfileRecord update(CfpSpeakerProfileRecord profile) {
        return jdbi.withHandle(handle ->
            handle.createUpdate("""
                UPDATE cfp_speaker_profile SET
                    name = :name,
                    email = :email,
                    bio = :bio,
                    github_handle = :githubHandle,
                    linkedin_url = :linkedinUrl,
                    twitter_handle = :twitterHandle,
                    profile_pic_url = :profilePicUrl,
                    speaker_id = :speakerId,
                    updated_at = :updatedAt,
                    version = version + 1
                WHERE id = :id
                RETURNING *
                """)
                .bind("id", profile.id())
                .bind("name", profile.name())
                .bind("email", profile.email())
                .bind("bio", profile.bio())
                .bind("githubHandle", profile.githubHandle())
                .bind("linkedinUrl", profile.linkedinUrl())
                .bind("twitterHandle", profile.twitterHandle())
                .bind("profilePicUrl", profile.profilePicUrl())
                .bind("speakerId", profile.speakerId())
                .bind("updatedAt", profile.updatedAt())
                .executeAndReturnGeneratedKeys()
                .map(new CfpSpeakerProfileMapper())
                .one()
        );
    }
    
    @Override
    public Optional<CfpSpeakerProfileRecord> findById(Long id) {
        return jdbi.withHandle(handle ->
            handle.createQuery("SELECT * FROM cfp_speaker_profile WHERE id = :id")
                .bind("id", id)
                .map(new CfpSpeakerProfileMapper())
                .findOne()
        );
    }
    
    @Override
    public Optional<CfpSpeakerProfileRecord> findByUserId(String userId) {
        return jdbi.withHandle(handle ->
            handle.createQuery("SELECT * FROM cfp_speaker_profile WHERE user_id = :userId")
                .bind("userId", userId)
                .map(new CfpSpeakerProfileMapper())
                .findOne()
        );
    }
    
    @Override
    public Optional<CfpSpeakerProfileRecord> findByEmail(String email) {
        return jdbi.withHandle(handle ->
            handle.createQuery("SELECT * FROM cfp_speaker_profile WHERE LOWER(email) = LOWER(:email)")
                .bind("email", email)
                .map(new CfpSpeakerProfileMapper())
                .findOne()
        );
    }
    
    @Override
    public List<CfpSpeakerProfileRecord> findAll() {
        return jdbi.withHandle(handle ->
            handle.createQuery("SELECT * FROM cfp_speaker_profile ORDER BY name")
                .map(new CfpSpeakerProfileMapper())
                .list()
        );
    }
    
    @Override
    public boolean existsByUserId(String userId) {
        return jdbi.withHandle(handle ->
            handle.createQuery("SELECT COUNT(*) FROM cfp_speaker_profile WHERE user_id = :userId")
                .bind("userId", userId)
                .mapTo(Integer.class)
                .one() > 0
        );
    }
    
    @Override
    public void delete(Long id) {
        jdbi.withHandle(handle ->
            handle.createUpdate("DELETE FROM cfp_speaker_profile WHERE id = :id")
                .bind("id", id)
                .execute()
        );
    }
    
    private static class CfpSpeakerProfileMapper implements RowMapper<CfpSpeakerProfileRecord> {
        @Override
        public CfpSpeakerProfileRecord map(ResultSet rs, StatementContext ctx) throws SQLException {
            return new CfpSpeakerProfileRecord(
                rs.getLong("id"),
                rs.getString("user_id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("bio"),
                rs.getString("github_handle"),
                rs.getString("linkedin_url"),
                rs.getString("twitter_handle"),
                rs.getString("profile_pic_url"),
                rs.getObject("speaker_id", Long.class),
                rs.getObject("created_at", OffsetDateTime.class),
                rs.getObject("updated_at", OffsetDateTime.class)
            );
        }
    }
}