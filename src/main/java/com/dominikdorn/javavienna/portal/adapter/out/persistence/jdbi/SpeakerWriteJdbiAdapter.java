package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.port.out.SpeakerPort;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import org.jdbi.v3.core.Jdbi;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class SpeakerWriteJdbiAdapter implements SpeakerWritePort, SpeakerPort {
    
    private final Jdbi jdbi;
    
    public SpeakerWriteJdbiAdapter(Jdbi jdbi) {
        this.jdbi = jdbi;
    }
    
    @Override
    public SpeakerRecord save(SpeakerRecord speaker) {
        return jdbi.withHandle(handle -> {
            Long generatedId = handle.createUpdate("""
                INSERT INTO speakers (
                    name, bio, profile_pic_url, profile_image_uuid,
                    linkedin_url, twitter_handle, github_handle, website_url,
                    active, created_at, updated_at
                ) VALUES (
                    :name, :bio, :profilePicUrl, :profileImageUuid,
                    :linkedinUrl, :twitterHandle, :githubHandle, :websiteUrl,
                    :active, :createdAt, :updatedAt
                )
                RETURNING id
                """)
                .bind("name", speaker.name())
                .bind("bio", speaker.bio())
                .bind("profilePicUrl", speaker.profilePicUrl())
                .bind("profileImageUuid", speaker.profileImageUuid())
                .bind("linkedinUrl", speaker.linkedinUrl())
                .bind("twitterHandle", speaker.twitterHandle())
                .bind("githubHandle", speaker.githubHandle())
                .bind("websiteUrl", speaker.websiteUrl())
                .bind("active", speaker.active())
                .bind("createdAt", speaker.createdAt())
                .bind("updatedAt", speaker.updatedAt())
                .executeAndReturnGeneratedKeys("id")
                .mapTo(Long.class)
                .one();
            
            return speaker.withId(generatedId);
        });
    }
    
    @Override
    public SpeakerRecord update(SpeakerRecord speaker) {
        return jdbi.withHandle(handle -> {
            int rowsUpdated = handle.createUpdate("""
                UPDATE speakers SET
                    name = :name,
                    bio = :bio,
                    profile_pic_url = :profilePicUrl,
                    profile_image_uuid = :profileImageUuid,
                    linkedin_url = :linkedinUrl,
                    twitter_handle = :twitterHandle,
                    github_handle = :githubHandle,
                    website_url = :websiteUrl,
                    active = :active,
                    updated_at = :updatedAt
                WHERE id = :id
                """)
                .bind("id", speaker.id())
                .bind("name", speaker.name())
                .bind("bio", speaker.bio())
                .bind("profilePicUrl", speaker.profilePicUrl())
                .bind("profileImageUuid", speaker.profileImageUuid())
                .bind("linkedinUrl", speaker.linkedinUrl())
                .bind("twitterHandle", speaker.twitterHandle())
                .bind("githubHandle", speaker.githubHandle())
                .bind("websiteUrl", speaker.websiteUrl())
                .bind("active", speaker.active())
                .bind("updatedAt", LocalDateTime.now())
                .execute();
            
            if (rowsUpdated == 0) {
                throw new IllegalArgumentException("Speaker not found with id: " + speaker.id());
            }
            
            return speaker.withUpdatedAt(LocalDateTime.now());
        });
    }
    
    @Override
    public boolean deleteById(Long speakerId) {
        return jdbi.withHandle(handle -> {
            int rowsDeleted = handle.createUpdate("DELETE FROM speakers WHERE id = :id")
                .bind("id", speakerId)
                .execute();
            return rowsDeleted > 0;
        });
    }
    
    @Override
    public boolean deactivate(Long speakerId) {
        return jdbi.withHandle(handle -> {
            int rowsUpdated = handle.createUpdate("""
                UPDATE speakers 
                SET active = false, updated_at = :updatedAt
                WHERE id = :id
                """)
                .bind("id", speakerId)
                .bind("updatedAt", LocalDateTime.now())
                .execute();
            return rowsUpdated > 0;
        });
    }
    
    @Override
    public Optional<SpeakerRecord> findByName(String name) {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, name, bio, profile_pic_url, profile_image_uuid,
                       linkedin_url, twitter_handle, github_handle, website_url,
                       active, created_at, updated_at
                FROM speakers
                WHERE LOWER(name) = LOWER(:name)
                """)
                .bind("name", name)
                .map((rs, ctx) -> new SpeakerRecord(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getString("bio"),
                    rs.getString("profile_pic_url"),
                    rs.getObject("profile_image_uuid", UUID.class),
                    rs.getString("linkedin_url"),
                    rs.getString("twitter_handle"),
                    rs.getString("github_handle"),
                    rs.getString("website_url"),
                    rs.getBoolean("active"),
                    rs.getObject("created_at", LocalDateTime.class),
                    rs.getObject("updated_at", LocalDateTime.class)
                ))
                .findOne()
        );
    }
    
    @Override
    public Optional<SpeakerRecord> findById(Long id) {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, name, bio, profile_pic_url, profile_image_uuid,
                       linkedin_url, twitter_handle, github_handle, website_url,
                       active, created_at, updated_at
                FROM speakers
                WHERE id = :id
                """)
                .bind("id", id)
                .map((rs, ctx) -> new SpeakerRecord(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getString("bio"),
                    rs.getString("profile_pic_url"),
                    rs.getObject("profile_image_uuid", UUID.class),
                    rs.getString("linkedin_url"),
                    rs.getString("twitter_handle"),
                    rs.getString("github_handle"),
                    rs.getString("website_url"),
                    rs.getBoolean("active"),
                    rs.getObject("created_at", LocalDateTime.class),
                    rs.getObject("updated_at", LocalDateTime.class)
                ))
                .findOne()
        );
    }
    
    @Override
    public List<SpeakerRecord> findByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, name, bio, profile_pic_url, profile_image_uuid,
                       linkedin_url, twitter_handle, github_handle, website_url,
                       active, created_at, updated_at
                FROM speakers
                WHERE id IN (<ids>)
                """)
                .bindList("ids", ids)
                .map((rs, ctx) -> new SpeakerRecord(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getString("bio"),
                    rs.getString("profile_pic_url"),
                    rs.getObject("profile_image_uuid", UUID.class),
                    rs.getString("linkedin_url"),
                    rs.getString("twitter_handle"),
                    rs.getString("github_handle"),
                    rs.getString("website_url"),
                    rs.getBoolean("active"),
                    rs.getObject("created_at", LocalDateTime.class),
                    rs.getObject("updated_at", LocalDateTime.class)
                ))
                .list()
        );
    }
    
    @Override
    public List<SpeakerRecord> findAll() {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, name, bio, profile_pic_url, profile_image_uuid,
                       linkedin_url, twitter_handle, github_handle, website_url,
                       active, created_at, updated_at
                FROM speakers
                ORDER BY name
                """)
                .map((rs, ctx) -> new SpeakerRecord(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getString("bio"),
                    rs.getString("profile_pic_url"),
                    rs.getObject("profile_image_uuid", UUID.class),
                    rs.getString("linkedin_url"),
                    rs.getString("twitter_handle"),
                    rs.getString("github_handle"),
                    rs.getString("website_url"),
                    rs.getBoolean("active"),
                    rs.getObject("created_at", LocalDateTime.class),
                    rs.getObject("updated_at", LocalDateTime.class)
                ))
                .list()
        );
    }
    
    @Override
    public List<SpeakerRecord> findAllActive() {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, name, bio, profile_pic_url, profile_image_uuid,
                       linkedin_url, twitter_handle, github_handle, website_url,
                       active, created_at, updated_at
                FROM speakers
                WHERE active = true
                ORDER BY name
                """)
                .map((rs, ctx) -> new SpeakerRecord(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getString("bio"),
                    rs.getString("profile_pic_url"),
                    rs.getObject("profile_image_uuid", UUID.class),
                    rs.getString("linkedin_url"),
                    rs.getString("twitter_handle"),
                    rs.getString("github_handle"),
                    rs.getString("website_url"),
                    rs.getBoolean("active"),
                    rs.getObject("created_at", LocalDateTime.class),
                    rs.getObject("updated_at", LocalDateTime.class)
                ))
                .list()
        );
    }
    
    @Override
    public List<SpeakerRecord> searchActive(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return findAllActive();
        }
        
        String searchPattern = "%" + searchTerm.toLowerCase() + "%";
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, name, bio, profile_pic_url, profile_image_uuid,
                       linkedin_url, twitter_handle, github_handle, website_url,
                       active, created_at, updated_at
                FROM speakers
                WHERE active = true
                AND (LOWER(name) LIKE :searchPattern OR LOWER(bio) LIKE :searchPattern)
                ORDER BY name
                """)
                .bind("searchPattern", searchPattern)
                .map((rs, ctx) -> new SpeakerRecord(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getString("bio"),
                    rs.getString("profile_pic_url"),
                    rs.getObject("profile_image_uuid", UUID.class),
                    rs.getString("linkedin_url"),
                    rs.getString("twitter_handle"),
                    rs.getString("github_handle"),
                    rs.getString("website_url"),
                    rs.getBoolean("active"),
                    rs.getObject("created_at", LocalDateTime.class),
                    rs.getObject("updated_at", LocalDateTime.class)
                ))
                .list()
        );
    }
    
    @Override
    public boolean existsByName(String name) {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT COUNT(*) > 0
                FROM speakers
                WHERE LOWER(name) = LOWER(:name)
                """)
                .bind("name", name)
                .mapTo(Boolean.class)
                .one()
        );
    }
    
    @Override
    public boolean existsByNameAndNotId(String name, Long excludeId) {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT COUNT(*) > 0
                FROM speakers
                WHERE LOWER(name) = LOWER(:name)
                AND id != :excludeId
                """)
                .bind("name", name)
                .bind("excludeId", excludeId)
                .mapTo(Boolean.class)
                .one()
        );
    }
    
    @Override
    public void updateSpeakerBadges(Long speakerId, List<Long> badgeIds) {
        jdbi.useTransaction(handle -> {
            // First delete existing speaker badges
            handle.createUpdate("DELETE FROM speaker_speaker_badge WHERE speaker_id = :speakerId")
                .bind("speakerId", speakerId)
                .execute();
            
            // Then insert new badges if any
            if (badgeIds != null && !badgeIds.isEmpty()) {
                var batch = handle.prepareBatch("""
                    INSERT INTO speaker_speaker_badge (speaker_id, speaker_badge_id, assigned_date)
                    VALUES (:speakerId, :badgeId, :assignedDate)
                    """);
                
                LocalDateTime now = LocalDateTime.now();
                for (Long badgeId : badgeIds) {
                    batch.bind("speakerId", speakerId)
                         .bind("badgeId", badgeId)
                         .bind("assignedDate", LocalDate.now())
                         .add();
                }
                batch.execute();
            }
        });
    }
}