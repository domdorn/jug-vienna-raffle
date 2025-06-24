package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import com.dominikdorn.javavienna.portal.port.out.SpeakerListQueryPort;
import org.jdbi.v3.core.Jdbi;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class SpeakerListJdbiAdapter implements SpeakerListQueryPort {
    
    private final Jdbi jdbi;
    
    public SpeakerListJdbiAdapter(Jdbi jdbi) {
        this.jdbi = jdbi;
    }
    
    @Override
    public List<SpeakerListItem> findAllActiveSpeakersForListView() {
        return jdbi.withHandle(handle -> 
            handle.createQuery("""
                WITH speaker_stats AS (
                    SELECT 
                        s.id,
                        s.name,
                        s.bio,
                        s.profile_image_uuid,
                        s.profile_pic_url,
                        s.github_handle,
                        s.linkedin_url,
                        s.twitter_handle,
                        -- Current company (only one due to business rule)
                        MAX(CASE WHEN sc.current = true THEN c.name END) as current_company_name,
                        MAX(CASE WHEN sc.current = true THEN sc.job_title END) as job_title,
                        -- Talk counts
                        COUNT(DISTINCT t.id) as talk_count,
                        COUNT(DISTINCT CASE 
                            WHEN e.event_date >= CURRENT_DATE THEN t.id 
                        END) as upcoming_talk_count
                    FROM speakers s
                    LEFT JOIN speaker_company sc ON s.id = sc.speaker_id
                    LEFT JOIN companies c ON sc.company_id = c.id
                    LEFT JOIN talk_speakers ts ON s.id = ts.speaker_id
                    LEFT JOIN talks t ON ts.talk_id = t.id
                    LEFT JOIN events e ON t.event_id = e.id
                    WHERE s.active = true
                    GROUP BY s.id, s.name, s.bio, s.profile_image_uuid, 
                             s.profile_pic_url, s.github_handle, 
                             s.linkedin_url, s.twitter_handle
                )
                SELECT 
                    id,
                    name,
                    bio,
                    profile_image_uuid,
                    profile_pic_url,
                    current_company_name,
                    job_title,
                    talk_count,
                    upcoming_talk_count,
                    (github_handle IS NOT NULL) as has_github,
                    (linkedin_url IS NOT NULL) as has_linkedin,
                    (twitter_handle IS NOT NULL) as has_twitter
                FROM speaker_stats
                ORDER BY 
                    upcoming_talk_count DESC,  -- Active speakers first
                    talk_count DESC,           -- Then by experience
                    name ASC                   -- Then alphabetically
                """)
                .map((rs, ctx) -> new SpeakerListItem(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getString("bio"),
                    rs.getObject("profile_image_uuid", java.util.UUID.class),
                    rs.getString("profile_pic_url"),
                    rs.getString("current_company_name"),
                    rs.getString("job_title"),
                    rs.getInt("talk_count"),
                    rs.getInt("upcoming_talk_count"),
                    rs.getBoolean("has_github"),
                    rs.getBoolean("has_linkedin"),
                    rs.getBoolean("has_twitter")
                ))
                .list()
        );
    }
    
    @Override
    public List<SpeakerListItem> searchSpeakersForListView(String searchTerm) {
        String searchPattern = "%" + searchTerm.toLowerCase() + "%";
        
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                WITH speaker_matches AS (
                    SELECT 
                        s.id,
                        s.name,
                        s.bio,
                        s.profile_image_uuid,
                        s.profile_pic_url,
                        s.github_handle,
                        s.linkedin_url,
                        s.twitter_handle,
                        -- Current company
                        MAX(CASE WHEN sc.current = true THEN c.name END) as current_company_name,
                        MAX(CASE WHEN sc.current = true THEN sc.job_title END) as job_title,
                        -- Talk counts
                        COUNT(DISTINCT t.id) as talk_count,
                        COUNT(DISTINCT CASE 
                            WHEN e.event_date >= CURRENT_DATE THEN t.id 
                        END) as upcoming_talk_count,
                        -- Search relevance scoring
                        CASE 
                            WHEN LOWER(s.name) LIKE :searchPattern THEN 3
                            WHEN LOWER(c.name) LIKE :searchPattern THEN 2
                            WHEN LOWER(s.bio) LIKE :searchPattern THEN 1
                            ELSE 0
                        END as relevance
                    FROM speakers s
                    LEFT JOIN speaker_company sc ON s.id = sc.speaker_id
                    LEFT JOIN companies c ON sc.company_id = c.id
                    LEFT JOIN talk_speakers ts ON s.id = ts.speaker_id
                    LEFT JOIN talks t ON ts.talk_id = t.id
                    LEFT JOIN events e ON t.event_id = e.id
                    WHERE s.active = true
                    GROUP BY s.id, s.name, s.bio, s.profile_image_uuid,
                             s.profile_pic_url, s.github_handle,
                             s.linkedin_url, s.twitter_handle
                    HAVING MAX(CASE 
                        WHEN LOWER(s.name) LIKE :searchPattern THEN 1
                        WHEN LOWER(c.name) LIKE :searchPattern THEN 1
                        WHEN LOWER(s.bio) LIKE :searchPattern THEN 1
                        ELSE 0
                    END) = 1
                )
                SELECT 
                    id,
                    name,
                    bio,
                    profile_image_uuid,
                    profile_pic_url,
                    current_company_name,
                    job_title,
                    talk_count,
                    upcoming_talk_count,
                    (github_handle IS NOT NULL) as has_github,
                    (linkedin_url IS NOT NULL) as has_linkedin,
                    (twitter_handle IS NOT NULL) as has_twitter
                FROM speaker_matches
                ORDER BY 
                    relevance DESC,
                    upcoming_talk_count DESC,
                    talk_count DESC,
                    name ASC
                """)
                .bind("searchPattern", searchPattern)
                .map((rs, ctx) -> new SpeakerListItem(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getString("bio"),
                    rs.getObject("profile_image_uuid", java.util.UUID.class),
                    rs.getString("profile_pic_url"),
                    rs.getString("current_company_name"),
                    rs.getString("job_title"),
                    rs.getInt("talk_count"),
                    rs.getInt("upcoming_talk_count"),
                    rs.getBoolean("has_github"),
                    rs.getBoolean("has_linkedin"),
                    rs.getBoolean("has_twitter")
                ))
                .list()
        );
    }
}