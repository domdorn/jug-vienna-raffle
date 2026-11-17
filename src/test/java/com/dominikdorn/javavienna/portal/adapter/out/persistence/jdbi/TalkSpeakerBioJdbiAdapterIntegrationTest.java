package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.OffsetDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TalkSpeakerBioJdbiAdapterIntegrationTest extends BaseJdbiIntegrationTest {

  private static final java.time.Clock clock = java.time.Clock.systemDefaultZone();

  private TalkSpeakerBioJdbiAdapter adapter;
  private Long talkId;
  private Long speakerId;

  @BeforeEach
  void setUp() {
    clearDatabase();
    adapter = new TalkSpeakerBioJdbiAdapter(jdbi, clock);

    Long eventId =
        jdbi.withHandle(
            h ->
                h.createUpdate(
                        "INSERT INTO event (title, start_date_time) VALUES (:t, :d) RETURNING id")
                    .bind("t", "Test Event")
                    .bind("d", OffsetDateTime.parse("2025-01-01T18:00:00Z"))
                    .executeAndReturnGeneratedKeys("id")
                    .mapTo(Long.class)
                    .one());
    speakerId =
        jdbi.withHandle(
            h ->
                h.createUpdate("INSERT INTO speaker (name, bio) VALUES (:n, :b) RETURNING id")
                    .bind("n", "Jane Dev")
                    .bind("b", "default bio")
                    .executeAndReturnGeneratedKeys("id")
                    .mapTo(Long.class)
                    .one());
    talkId =
        jdbi.withHandle(
            h ->
                h.createUpdate(
                        "INSERT INTO talk (event_id, title) VALUES (:e, :t) RETURNING id")
                    .bind("e", eventId)
                    .bind("t", "A Talk")
                    .executeAndReturnGeneratedKeys("id")
                    .mapTo(Long.class)
                    .one());
  }

  @Test
  void setGetUpsertAndClear() {
    assertThat(adapter.getBio(talkId, speakerId)).isEmpty();

    adapter.setBio(talkId, speakerId, "bio as of this talk");
    assertThat(adapter.getBio(talkId, speakerId)).contains("bio as of this talk");
    assertThat(adapter.getBios(talkId)).containsEntry(speakerId, "bio as of this talk");

    // upsert replaces
    adapter.setBio(talkId, speakerId, "updated bio");
    assertThat(adapter.getBio(talkId, speakerId)).contains("updated bio");

    assertThat(adapter.clearBio(talkId, speakerId)).isTrue();
    assertThat(adapter.getBio(talkId, speakerId)).isEmpty();
    assertThat(adapter.getBios(talkId)).isEmpty();

    // clearing again reports nothing removed
    assertThat(adapter.clearBio(talkId, speakerId)).isFalse();
  }
}
