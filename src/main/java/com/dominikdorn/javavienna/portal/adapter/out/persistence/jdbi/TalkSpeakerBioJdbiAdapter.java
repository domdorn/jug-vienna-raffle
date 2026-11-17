package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import static com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi.JdbiTimestampHelper.*;

import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.jdbi.v3.core.Jdbi;
import org.springframework.stereotype.Repository;

import com.dominikdorn.javavienna.portal.port.out.TalkSpeakerBioPort;

/** JDBI implementation of {@link TalkSpeakerBioPort}. */
@Repository
public class TalkSpeakerBioJdbiAdapter implements TalkSpeakerBioPort {

  private final Jdbi jdbi;
  private final Clock clock;

  public TalkSpeakerBioJdbiAdapter(Jdbi jdbi, Clock clock) {
    this.jdbi = jdbi;
    this.clock = clock;
  }

  @Override
  public void setBio(Long talkId, Long speakerId, String bio) {
    jdbi.useHandle(
        handle ->
            handle
                .createUpdate(
                    """
                    INSERT INTO talk_speaker_bio (talk_id, speaker_id, bio, created_at, updated_at)
                    VALUES (:talkId, :speakerId, :bio, :now, :now)
                    ON CONFLICT (talk_id, speaker_id)
                    DO UPDATE SET bio = :bio, updated_at = :now
                    """)
                .bind("talkId", talkId)
                .bind("speakerId", speakerId)
                .bind("bio", bio)
                .bind("now", now(clock))
                .execute());
  }

  @Override
  public boolean clearBio(Long talkId, Long speakerId) {
    return jdbi.withHandle(
        handle ->
            handle
                    .createUpdate(
                        "DELETE FROM talk_speaker_bio WHERE talk_id = :talkId AND speaker_id = :speakerId")
                    .bind("talkId", talkId)
                    .bind("speakerId", speakerId)
                    .execute()
                > 0);
  }

  @Override
  public Optional<String> getBio(Long talkId, Long speakerId) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    "SELECT bio FROM talk_speaker_bio WHERE talk_id = :talkId AND speaker_id = :speakerId")
                .bind("talkId", talkId)
                .bind("speakerId", speakerId)
                .mapTo(String.class)
                .findOne());
  }

  @Override
  public Map<Long, String> getBios(Long talkId) {
    return jdbi.withHandle(
        handle -> {
          Map<Long, String> bios = new LinkedHashMap<>();
          handle
              .createQuery("SELECT speaker_id, bio FROM talk_speaker_bio WHERE talk_id = :talkId")
              .bind("talkId", talkId)
              .map(
                  (rs, ctx) -> {
                    bios.put(rs.getLong("speaker_id"), rs.getString("bio"));
                    return null;
                  })
              .list();
          return bios;
        });
  }
}
