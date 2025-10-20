package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import java.util.*;

import org.jdbi.v3.core.Jdbi;
import org.springframework.stereotype.Repository;

import com.dominikdorn.javavienna.portal.port.out.SpeakerDetailQueryPort;

@Repository
public class SpeakerDetailJdbiAdapter implements SpeakerDetailQueryPort {

  private final Jdbi jdbi;

  public SpeakerDetailJdbiAdapter(Jdbi jdbi) {
    this.jdbi = jdbi;
  }

  @Override
  public Optional<SpeakerDetail> findSpeakerDetailById(Long speakerId) {
    return jdbi.withHandle(
        handle -> {
          // First query: Get speaker basic info with current company
          Optional<SpeakerDetail> speakerOpt =
              handle
                  .createQuery(
                      """
                SELECT
                    s.id,
                    s.name,
                    s.bio,
                    s.profile_pic_url,
                    img.uuid as profile_image_uuid,
                    s.linkedin_url,
                    s.twitter_handle,
                    s.github_handle,
                    s.website_url,
                    -- Current company info
                    cc.name as current_company_name,
                    sc.job_title as current_job_title
                FROM speaker s
                LEFT JOIN image img ON s.profile_image_id = img.id
                LEFT JOIN speaker_company sc ON s.id = sc.speaker_id AND sc.is_current = true
                LEFT JOIN company cc ON sc.company_id = cc.id
                WHERE s.id = :speakerId
                """)
                  .bind("speakerId", speakerId)
                  .map(
                      (rs, ctx) ->
                          new SpeakerDetail(
                              rs.getLong("id"),
                              rs.getString("name"),
                              rs.getString("bio"),
                              rs.getString("profile_pic_url"),
                              rs.getObject("profile_image_uuid", UUID.class),
                              rs.getString("current_company_name"),
                              rs.getString("current_job_title"),
                              rs.getString("linkedin_url"),
                              rs.getString("twitter_handle"),
                              rs.getString("github_handle"),
                              rs.getString("website_url"),
                              new ArrayList<>(), // Will be filled later
                              new ArrayList<>() // Will be filled later
                              ))
                  .findOne();

          if (speakerOpt.isEmpty()) {
            return Optional.empty();
          }

          SpeakerDetail speaker = speakerOpt.get();

          // Second query: Get all talks with events and company at event time
          List<TalkDetail> talks =
              handle
                  .createQuery(
                      """
                WITH talk_events AS (
                    SELECT
                        t.id as talk_id,
                        t.title,
                        t.duration_minutes,
                        e.id as event_id,
                        e.title as event_title,
                        e.start_date_time as event_start_date_time,
                        -- Get company at event date using lateral join
                        comp.company_name,
                        comp.job_title
                    FROM talk t
                    INNER JOIN talk_speaker ts ON t.id = ts.talk_id
                    INNER JOIN event e ON t.event_id = e.id
                    LEFT JOIN LATERAL (
                        SELECT
                            c.name as company_name,
                            sc.job_title
                        FROM speaker_company sc
                        INNER JOIN company c ON sc.company_id = c.id
                        WHERE sc.speaker_id = :speakerId
                        AND sc.start_date <= e.start_date_time::date
                        AND (sc.end_date IS NULL OR sc.end_date >= e.start_date_time::date)
                        ORDER BY sc.start_date DESC
                        LIMIT 1
                    ) comp ON true
                    WHERE ts.speaker_id = :speakerId
                )
                SELECT * FROM talk_events
                ORDER BY event_start_date_time DESC NULLS LAST
                """)
                  .bind("speakerId", speakerId)
                  .map(
                      (rs, ctx) ->
                          new TalkDetail(
                              rs.getLong("talk_id"),
                              rs.getString("title"),
                              rs.getObject("duration_minutes", Integer.class),
                              rs.getLong("event_id"),
                              rs.getString("event_title"),
                              rs.getObject("event_start_date_time", java.time.OffsetDateTime.class),
                              rs.getString("company_name"),
                              rs.getString("job_title")))
                  .list();

          // Third query: Get career history
          List<CareerDetail> careerHistory =
              handle
                  .createQuery(
                      """
                SELECT
                    c.id as company_id,
                    c.name as company_name,
                    sc.job_title,
                    sc.start_date,
                    sc.end_date,
                    sc.is_current as is_current
                FROM speaker_company sc
                INNER JOIN company c ON sc.company_id = c.id
                WHERE sc.speaker_id = :speakerId
                ORDER BY sc.start_date DESC NULLS LAST
                """)
                  .bind("speakerId", speakerId)
                  .map(
                      (rs, ctx) ->
                          new CareerDetail(
                              rs.getLong("company_id"),
                              rs.getString("company_name"),
                              rs.getString("job_title"),
                              rs.getObject("start_date", java.time.LocalDate.class),
                              rs.getObject("end_date", java.time.LocalDate.class),
                              rs.getBoolean("is_current")))
                  .list();

          // Return speaker with all data
          return Optional.of(
              new SpeakerDetail(
                  speaker.id(),
                  speaker.name(),
                  speaker.bio(),
                  speaker.profilePicUrl(),
                  speaker.profileImageUuid(),
                  speaker.currentCompanyName(),
                  speaker.currentJobTitle(),
                  speaker.linkedinUrl(),
                  speaker.twitterHandle(),
                  speaker.githubHandle(),
                  speaker.websiteUrl(),
                  talks,
                  careerHistory));
        });
  }
}
