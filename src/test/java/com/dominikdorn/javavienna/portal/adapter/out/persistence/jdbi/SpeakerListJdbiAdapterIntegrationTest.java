package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.port.out.SpeakerListQueryPort;

class SpeakerListJdbiAdapterIntegrationTest extends BaseJdbiIntegrationTest {

  @Autowired private SpeakerListJdbiAdapter speakerListAdapter;

  @Autowired private SpeakerWriteJdbiAdapter speakerAdapter;

  @Autowired private CompanyWriteJdbiAdapter companyAdapter;

  @Autowired private TalkWriteJdbiAdapter talkAdapter;

  @BeforeEach
  void setUp() {
    clearDatabase();
  }

  @Test
  void findAllActiveSpeakersForListView_shouldReturnSpeakersWithCurrentCompanyAndTalkCount() {
    // Given
    CompanyRecord company1 =
        companyAdapter.save(
            new CompanyRecord(
                null,
                "Tech Corp",
                null,
                null,
                "https://techcorp.com",
                "Tech company",
                LocalDateTime.now(),
                LocalDateTime.now()));

    CompanyRecord company2 =
        companyAdapter.save(
            new CompanyRecord(
                null,
                "Old Corp",
                null,
                null,
                "https://oldcorp.com",
                "Old company",
                LocalDateTime.now(),
                LocalDateTime.now()));

    // Create an image record for speaker1's profile
    UUID profileImageUuid = UUID.randomUUID();
    Long profileImageId =
        jdbi.withHandle(
            handle ->
                handle
                    .createUpdate(
                        "INSERT INTO image (uuid, original_filename, content_type, file_size, width, height, relative_path, uploaded_at) "
                            + "VALUES (:uuid, :filename, :contentType, :fileSize, :width, :height, :relativePath, :uploadedAt)")
                    .bind("uuid", profileImageUuid)
                    .bind("filename", "john-profile.jpg")
                    .bind("contentType", "image/jpeg")
                    .bind("fileSize", 12345L)
                    .bind("width", 200)
                    .bind("height", 200)
                    .bind("relativePath", "/images/speakers/john-profile.jpg")
                    .bind("uploadedAt", LocalDateTime.now())
                    .executeAndReturnGeneratedKeys("id")
                    .mapTo(Long.class)
                    .one());

    SpeakerRecord speaker1 =
        speakerAdapter.save(
            new SpeakerRecord(
                null,
                "John Doe",
                "Java expert",
                "https://example.com/john.jpg",
                profileImageUuid,
                "https://linkedin.com/in/johndoe",
                "@johndoe",
                "johndoe",
                "https://johndoe.com",
                true,
                LocalDateTime.now(),
                LocalDateTime.now()));

    // Update speaker with the profile_image_id
    jdbi.useHandle(
        handle ->
            handle
                .createUpdate(
                    "UPDATE speaker SET profile_image_id = :imageId WHERE id = :speakerId")
                .bind("imageId", profileImageId)
                .bind("speakerId", speaker1.id())
                .execute());

    SpeakerRecord speaker2 =
        speakerAdapter.save(
            new SpeakerRecord(
                null,
                "Jane Smith",
                "Cloud expert",
                null,
                null,
                null,
                null,
                "janesmith",
                null,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()));

    // Set current companies
    companyAdapter.saveSpeakerCompany(
        new SpeakerCompanyRecord(
            null,
            speaker1.id(),
            company1.id(),
            LocalDate.now().minusYears(2),
            null,
            "Senior Developer",
            true,
            LocalDateTime.now(),
            LocalDateTime.now()));

    // Past company for speaker1
    companyAdapter.saveSpeakerCompany(
        new SpeakerCompanyRecord(
            null,
            speaker1.id(),
            company2.id(),
            LocalDate.now().minusYears(5),
            LocalDate.now().minusYears(2),
            "Junior Developer",
            false,
            LocalDateTime.now(),
            LocalDateTime.now()));

    // Create events and talks
    Long event1Id =
        jdbi.withHandle(
            handle -> {
              return handle
                  .createUpdate(
                      "INSERT INTO event (title, description, start_date_time, duration, meetup_event_url, "
                          + "venue_id, how_to_find_us, status, created_at, updated_at) "
                          + "VALUES (:title, :description, :startDateTime, :duration, :meetupEventUrl, "
                          + ":venueId, :howToFindUs, :status, :createdAt, :updatedAt)")
                  .bind("title", "Past Event")
                  .bind("description", "Description")
                  .bind(
                      "startDateTime", LocalDateTime.now().minusDays(30).withHour(18).withMinute(0))
                  .bind("duration", "PT3H")
                  .bind("meetupEventUrl", "https://meetup.com/past")
                  .bind("venueId", (String) null)
                  .bind("howToFindUs", "online")
                  .bind("status", "COMPLETED")
                  .bind("createdAt", LocalDateTime.now())
                  .bind("updatedAt", LocalDateTime.now())
                  .executeAndReturnGeneratedKeys("id")
                  .mapTo(Long.class)
                  .one();
            });

    Long event2Id =
        jdbi.withHandle(
            handle -> {
              return handle
                  .createUpdate(
                      "INSERT INTO event (title, description, start_date_time, duration, meetup_event_url, "
                          + "venue_id, how_to_find_us, status, created_at, updated_at) "
                          + "VALUES (:title, :description, :startDateTime, :duration, :meetupEventUrl, "
                          + ":venueId, :howToFindUs, :status, :createdAt, :updatedAt)")
                  .bind("title", "Future Event")
                  .bind("description", "Description")
                  .bind("startDateTime", LocalDateTime.now().plusDays(7).withHour(18).withMinute(0))
                  .bind("duration", "PT3H")
                  .bind("meetupEventUrl", "https://meetup.com/future")
                  .bind("venueId", (String) null)
                  .bind("howToFindUs", "online")
                  .bind("status", "SCHEDULED")
                  .bind("createdAt", LocalDateTime.now())
                  .bind("updatedAt", LocalDateTime.now())
                  .executeAndReturnGeneratedKeys("id")
                  .mapTo(Long.class)
                  .one();
            });

    // Speaker1 has 2 talks (1 past, 1 future)
    talkAdapter.save(
        new TalkRecord(
            null,
            "Java Talk",
            "About Java",
            45,
            1,
            List.of(speaker1.id()),
            "en",
            "en",
            LocalDateTime.now(),
            LocalDateTime.now(),
            List.of()),
        event1Id);

    talkAdapter.save(
        new TalkRecord(
            null,
            "Spring Talk",
            "About Spring",
            30,
            1,
            List.of(speaker1.id()),
            "en",
            "en",
            LocalDateTime.now(),
            LocalDateTime.now(),
            List.of()),
        event2Id);

    // Speaker2 has 1 future talk
    talkAdapter.save(
        new TalkRecord(
            null,
            "Cloud Talk",
            "About Cloud",
            60,
            2,
            List.of(speaker2.id()),
            "en",
            "en",
            LocalDateTime.now(),
            LocalDateTime.now(),
            List.of()),
        event2Id);

    // When
    List<SpeakerListQueryPort.SpeakerListItem> speakers =
        speakerListAdapter.findAllActiveSpeakersForListView();

    // Then
    assertThat(speakers).hasSize(2);

    // Both speakers have upcoming talks, so they should be ordered by talk count
    // speaker1 has 2 talks total, speaker2 has 1 talk
    SpeakerListQueryPort.SpeakerListItem speaker1Item = speakers.get(0);
    assertThat(speaker1Item.name()).isEqualTo("John Doe");
    assertThat(speaker1Item.bio()).isEqualTo("Java expert");
    assertThat(speaker1Item.profileImageUuid()).isEqualTo(profileImageUuid);
    assertThat(speaker1Item.profilePicUrl()).isEqualTo("https://example.com/john.jpg");
    assertThat(speaker1Item.currentCompanyName()).isEqualTo("Tech Corp");
    assertThat(speaker1Item.jobTitle()).isEqualTo("Senior Developer");
    assertThat(speaker1Item.talkCount()).isEqualTo(2);
    assertThat(speaker1Item.upcomingTalkCount()).isEqualTo(1);
    assertThat(speaker1Item.hasGithub()).isTrue();
    assertThat(speaker1Item.hasLinkedIn()).isTrue();
    assertThat(speaker1Item.hasTwitter()).isTrue();

    SpeakerListQueryPort.SpeakerListItem speaker2Item = speakers.get(1);
    assertThat(speaker2Item.name()).isEqualTo("Jane Smith");
    assertThat(speaker2Item.currentCompanyName()).isNull();
    assertThat(speaker2Item.talkCount()).isEqualTo(1);
    assertThat(speaker2Item.upcomingTalkCount()).isEqualTo(1);
    assertThat(speaker2Item.hasGithub()).isTrue();
    assertThat(speaker2Item.hasLinkedIn()).isFalse();
    assertThat(speaker2Item.hasTwitter()).isFalse();
  }

  @Test
  void findAllActiveSpeakersForListView_shouldReturnOnlyActiveSpeakers() {
    // Given
    SpeakerRecord activeSpeaker1 =
        speakerAdapter.save(
            new SpeakerRecord(
                null,
                "Active 1",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()));

    SpeakerRecord activeSpeaker2 =
        speakerAdapter.save(
            new SpeakerRecord(
                null,
                "Active 2",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()));

    SpeakerRecord inactiveSpeaker =
        speakerAdapter.save(
            new SpeakerRecord(
                null,
                "Inactive",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                false,
                LocalDateTime.now(),
                LocalDateTime.now()));

    // When
    List<SpeakerListQueryPort.SpeakerListItem> activeSpeakers =
        speakerListAdapter.findAllActiveSpeakersForListView();

    // Then
    assertThat(activeSpeakers).hasSize(2);
    assertThat(activeSpeakers)
        .extracting(SpeakerListQueryPort.SpeakerListItem::name)
        .containsExactlyInAnyOrder("Active 1", "Active 2");
  }

  @Test
  void searchSpeakersForListView_shouldFindByNameAndBio() {
    // Given
    CompanyRecord company =
        companyAdapter.save(
            new CompanyRecord(
                null,
                "Tech Corp",
                null,
                null,
                null,
                null,
                LocalDateTime.now(),
                LocalDateTime.now()));

    SpeakerRecord speaker1 =
        speakerAdapter.save(
            new SpeakerRecord(
                null,
                "John Developer",
                "Works with Java",
                null,
                null,
                null,
                null,
                null,
                null,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()));

    SpeakerRecord speaker2 =
        speakerAdapter.save(
            new SpeakerRecord(
                null,
                "Jane Tech",
                "Python developer",
                null,
                null,
                null,
                null,
                null,
                null,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()));

    SpeakerRecord speaker3 =
        speakerAdapter.save(
            new SpeakerRecord(
                null,
                "Bob Data",
                "Data scientist working with Java",
                null,
                null,
                null,
                null,
                null,
                null,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()));

    // Set company relationships
    companyAdapter.saveSpeakerCompany(
        new SpeakerCompanyRecord(
            null,
            speaker1.id(),
            company.id(),
            LocalDate.now().minusYears(1),
            null,
            "Developer",
            true,
            LocalDateTime.now(),
            LocalDateTime.now()));

    companyAdapter.saveSpeakerCompany(
        new SpeakerCompanyRecord(
            null,
            speaker2.id(),
            company.id(),
            LocalDate.now().minusMonths(6),
            null,
            "Senior Developer",
            true,
            LocalDateTime.now(),
            LocalDateTime.now()));

    // When - search by name
    List<SpeakerListQueryPort.SpeakerListItem> byName =
        speakerListAdapter.searchSpeakersForListView("john");

    // When - search by company name
    List<SpeakerListQueryPort.SpeakerListItem> byCompany =
        speakerListAdapter.searchSpeakersForListView("Tech");

    // When - search by bio content
    List<SpeakerListQueryPort.SpeakerListItem> byBio =
        speakerListAdapter.searchSpeakersForListView("java");

    // Then
    assertThat(byName).hasSize(1);
    assertThat(byName.get(0).name()).isEqualTo("John Developer");

    assertThat(byCompany).hasSize(2);
    assertThat(byCompany)
        .extracting(SpeakerListQueryPort.SpeakerListItem::name)
        .containsExactlyInAnyOrder("John Developer", "Jane Tech");

    assertThat(byBio).hasSize(2);
    assertThat(byBio)
        .extracting(SpeakerListQueryPort.SpeakerListItem::name)
        .containsExactlyInAnyOrder("John Developer", "Bob Data");
  }

  @Test
  void shouldReturnSpeakersOrderedByUpcomingTalksThenTotalTalksThenName() {
    // Given
    speakerAdapter.save(
        new SpeakerRecord(
            null,
            "Zara",
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            true,
            LocalDateTime.now(),
            LocalDateTime.now()));

    speakerAdapter.save(
        new SpeakerRecord(
            null,
            "Alice",
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            true,
            LocalDateTime.now(),
            LocalDateTime.now()));

    speakerAdapter.save(
        new SpeakerRecord(
            null,
            "Bob",
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            true,
            LocalDateTime.now(),
            LocalDateTime.now()));

    // When
    List<SpeakerListQueryPort.SpeakerListItem> speakers =
        speakerListAdapter.findAllActiveSpeakersForListView();

    // Then - with no talks, should be ordered by name
    assertThat(speakers)
        .extracting(SpeakerListQueryPort.SpeakerListItem::name)
        .containsExactly("Alice", "Bob", "Zara");
  }

  @Test
  void shouldHandleSpeakersWithoutTalks() {
    // Given
    SpeakerRecord speakerWithoutTalks =
        speakerAdapter.save(
            new SpeakerRecord(
                null,
                "No Talks Speaker",
                "Developer",
                null,
                null,
                null,
                null,
                null,
                null,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()));

    // When
    List<SpeakerListQueryPort.SpeakerListItem> speakers =
        speakerListAdapter.findAllActiveSpeakersForListView();

    // Then
    assertThat(speakers).hasSize(1);
    assertThat(speakers.get(0).talkCount()).isEqualTo(0);
    assertThat(speakers.get(0).upcomingTalkCount()).isEqualTo(0);
  }

  @Test
  void shouldHandleMultipleTalksPerSpeaker() {
    // Given
    SpeakerRecord speaker =
        speakerAdapter.save(
            new SpeakerRecord(
                null,
                "Prolific Speaker",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()));

    // Create events
    Long event1Id =
        jdbi.withHandle(
            handle -> {
              return handle
                  .createUpdate(
                      "INSERT INTO event (title, description, start_date_time, duration, meetup_event_url, "
                          + "venue_id, how_to_find_us, status, created_at, updated_at) "
                          + "VALUES (:title, :description, :startDateTime, :duration, :meetupEventUrl, "
                          + ":venueId, :howToFindUs, :status, :createdAt, :updatedAt)")
                  .bind("title", "Event 1")
                  .bind("description", "Description")
                  .bind(
                      "startDateTime", LocalDateTime.now().minusDays(60).withHour(18).withMinute(0))
                  .bind("duration", "PT3H")
                  .bind("meetupEventUrl", "https://meetup.com/event1")
                  .bind("venueId", (String) null)
                  .bind("howToFindUs", "online")
                  .bind("status", "COMPLETED")
                  .bind("createdAt", LocalDateTime.now())
                  .bind("updatedAt", LocalDateTime.now())
                  .executeAndReturnGeneratedKeys("id")
                  .mapTo(Long.class)
                  .one();
            });

    Long event2Id =
        jdbi.withHandle(
            handle -> {
              return handle
                  .createUpdate(
                      "INSERT INTO event (title, description, start_date_time, duration, meetup_event_url, "
                          + "venue_id, how_to_find_us, status, created_at, updated_at) "
                          + "VALUES (:title, :description, :startDateTime, :duration, :meetupEventUrl, "
                          + ":venueId, :howToFindUs, :status, :createdAt, :updatedAt)")
                  .bind("title", "Event 2")
                  .bind("description", "Description")
                  .bind(
                      "startDateTime", LocalDateTime.now().plusDays(10).withHour(18).withMinute(0))
                  .bind("duration", "PT3H")
                  .bind("meetupEventUrl", "https://meetup.com/event2")
                  .bind("venueId", (String) null)
                  .bind("howToFindUs", "online")
                  .bind("status", "SCHEDULED")
                  .bind("createdAt", LocalDateTime.now())
                  .bind("updatedAt", LocalDateTime.now())
                  .executeAndReturnGeneratedKeys("id")
                  .mapTo(Long.class)
                  .one();
            });

    Long event3Id =
        jdbi.withHandle(
            handle -> {
              return handle
                  .createUpdate(
                      "INSERT INTO event (title, description, start_date_time, duration, meetup_event_url, "
                          + "venue_id, how_to_find_us, status, created_at, updated_at) "
                          + "VALUES (:title, :description, :startDateTime, :duration, :meetupEventUrl, "
                          + ":venueId, :howToFindUs, :status, :createdAt, :updatedAt)")
                  .bind("title", "Event 3")
                  .bind("description", "Description")
                  .bind(
                      "startDateTime", LocalDateTime.now().plusDays(30).withHour(18).withMinute(0))
                  .bind("duration", "PT3H")
                  .bind("meetupEventUrl", "https://meetup.com/event3")
                  .bind("venueId", (String) null)
                  .bind("howToFindUs", "online")
                  .bind("status", "SCHEDULED")
                  .bind("createdAt", LocalDateTime.now())
                  .bind("updatedAt", LocalDateTime.now())
                  .executeAndReturnGeneratedKeys("id")
                  .mapTo(Long.class)
                  .one();
            });

    // Add talks
    talkAdapter.save(
        new TalkRecord(
            null,
            "Talk 1",
            "Description",
            30,
            1,
            List.of(speaker.id()),
            "en",
            "en",
            LocalDateTime.now(),
            LocalDateTime.now(),
            List.of()),
        event1Id);

    talkAdapter.save(
        new TalkRecord(
            null,
            "Talk 2",
            "Description",
            45,
            1,
            List.of(speaker.id()),
            "en",
            "en",
            LocalDateTime.now(),
            LocalDateTime.now(),
            List.of()),
        event2Id);

    talkAdapter.save(
        new TalkRecord(
            null,
            "Talk 3",
            "Description",
            60,
            1,
            List.of(speaker.id()),
            "en",
            "en",
            LocalDateTime.now(),
            LocalDateTime.now(),
            List.of()),
        event3Id);

    // When
    List<SpeakerListQueryPort.SpeakerListItem> speakers =
        speakerListAdapter.findAllActiveSpeakersForListView();

    // Then
    assertThat(speakers).hasSize(1);
    assertThat(speakers.get(0).talkCount()).isEqualTo(3);
    assertThat(speakers.get(0).upcomingTalkCount()).isEqualTo(2);
  }
}
