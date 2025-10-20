package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkResourceRecord;

class TalkWriteJdbiAdapterIntegrationTest extends BaseJdbiIntegrationTest {

  @Autowired private TalkWriteJdbiAdapter talkAdapter;

  @Autowired private EventDraftJdbiAdapter eventAdapter;

  @Autowired private SpeakerWriteJdbiAdapter speakerAdapter;

  private Long eventId;
  private Long speaker1Id;
  private Long speaker2Id;

  @BeforeEach
  void setUp() {
    clearDatabase();

    // Create test event
    EventDraftRecord eventDraft =
        new EventDraftRecord(
            null, // id
            "JUG Vienna Test Event", // title
            "Test event description", // description
            OffsetDateTime.of(
                LocalDate.now().plusDays(30), LocalTime.of(18, 0), ZoneOffset.UTC), // startDateTime
            "3h", // duration
            null, // venueId
            null, // howToFindUs
            null, // latitude
            null, // longitude
            EventDraftRecord.EventDraftStatus.DRAFT, // status
            "DRAFT", // publishStatus
            null, // question
            true, // selfRsvp
            null, // featuredPhotoId
            List.of(), // eventHosts
            List.of(), // topics
            List.of(), // attributes
            null, // speakerName
            null, // speakerBio
            null, // speakerCompany
            false, // isPaidEvent
            null, // feeAmount
            "EUR", // feeCurrency
            null, // feeDescription
            null, // rsvpOpenTime
            null, // rsvpCloseTime
            null, // guestLimit
            false, // allowGuests
            OffsetDateTime.now(), // createdAt
            OffsetDateTime.now(), // updatedAt
            null, // meetupEventId
            "https://meetup.com/test", // meetupEventUrl
            null, // meetupId
            null, // syncStatus
            null, // lastSyncedAt
            null, // token
            false, // prizesEnabled
            null, // raffleExecutedAt
            List.of(), // prizes
            List.of(), // talks
            List.of() // participants
            );
    EventDraftRecord savedEvent = eventAdapter.saveEventDraft(eventDraft);
    eventId = savedEvent.id();

    // Create test speakers
    SpeakerRecord speaker1 =
        new SpeakerRecord(
            null,
            "John Doe",
            "Expert in Java",
            null, // profilePicUrl
            null, // profileImageUuid
            "https://linkedin.com/in/johndoe",
            "john_doe",
            "johndoe",
            null, // websiteUrl
            true,
            LocalDateTime.now(),
            LocalDateTime.now());
    SpeakerRecord savedSpeaker1 = speakerAdapter.save(speaker1);
    speaker1Id = savedSpeaker1.id();

    SpeakerRecord speaker2 =
        new SpeakerRecord(
            null,
            "Jane Smith",
            "Cloud Architecture Expert",
            null, // profilePicUrl
            null, // profileImageUuid
            "https://linkedin.com/in/janesmith",
            "jane_smith",
            "janesmith",
            null, // websiteUrl
            true,
            LocalDateTime.now(),
            LocalDateTime.now());
    SpeakerRecord savedSpeaker2 = speakerAdapter.save(speaker2);
    speaker2Id = savedSpeaker2.id();
  }

  @Test
  void save_shouldCreateNewTalk() {
    // Given
    TalkRecord talk =
        new TalkRecord(
            null,
            "Introduction to Spring Boot",
            "A comprehensive overview of Spring Boot framework",
            45,
            1,
            Arrays.asList(speaker1Id),
            "en",
            "en",
            LocalDateTime.now(),
            LocalDateTime.now(),
            List.of());

    // When
    TalkRecord savedTalk = talkAdapter.save(talk, eventId);

    // Then
    assertThat(savedTalk.id()).isNotNull();
    assertThat(savedTalk.title()).isEqualTo(talk.title());
    assertThat(savedTalk.description()).isEqualTo(talk.description());
    assertThat(savedTalk.durationMinutes()).isEqualTo(talk.durationMinutes());
    assertThat(savedTalk.orderIndex()).isEqualTo(talk.orderIndex());
    assertThat(savedTalk.speakerIds()).containsExactly(speaker1Id);
    assertThat(savedTalk.talkLanguage()).isEqualTo(talk.talkLanguage());
    assertThat(savedTalk.slidesLanguage()).isEqualTo(talk.slidesLanguage());
  }

  @Test
  void save_shouldCreateTalkWithMultipleSpeakers() {
    // Given
    TalkRecord talk =
        new TalkRecord(
            null,
            "Microservices Architecture",
            "Building scalable microservices",
            60,
            2,
            Arrays.asList(speaker1Id, speaker2Id),
            "en",
            "en",
            LocalDateTime.now(),
            LocalDateTime.now(),
            List.of());

    // When
    TalkRecord savedTalk = talkAdapter.save(talk, eventId);

    // Then
    assertThat(savedTalk.speakerIds()).containsExactlyInAnyOrder(speaker1Id, speaker2Id);
  }

  @Test
  void save_shouldCreateTalkWithResources() {
    // Given
    List<TalkResourceRecord> resources =
        Arrays.asList(
            new TalkResourceRecord(
                null,
                null,
                TalkResourceRecord.ResourceType.SLIDES,
                "https://slides.com/talk1",
                "Presentation Slides",
                1,
                LocalDateTime.now(),
                LocalDateTime.now()),
            new TalkResourceRecord(
                null,
                null,
                TalkResourceRecord.ResourceType.CODE,
                "https://github.com/repo",
                "Source Code",
                2,
                LocalDateTime.now(),
                LocalDateTime.now()));

    TalkRecord talk =
        new TalkRecord(
            null,
            "Advanced Java Features",
            "Deep dive into Java 17+",
            75,
            3,
            Arrays.asList(speaker1Id),
            "en",
            "en",
            LocalDateTime.now(),
            LocalDateTime.now(),
            resources);

    // When
    TalkRecord savedTalk = talkAdapter.save(talk, eventId);

    // Then
    assertThat(savedTalk.resources()).hasSize(2);
    assertThat(savedTalk.resources().get(0).id()).isNotNull();
    assertThat(savedTalk.resources().get(0).resourceType())
        .isEqualTo(TalkResourceRecord.ResourceType.SLIDES);
    assertThat(savedTalk.resources().get(1).resourceType())
        .isEqualTo(TalkResourceRecord.ResourceType.CODE);
  }

  @Test
  void update_shouldUpdateExistingTalk() {
    // Given
    TalkRecord talk =
        new TalkRecord(
            null,
            "Original Title",
            "Original description",
            30,
            1,
            Arrays.asList(speaker1Id),
            "en",
            "en",
            LocalDateTime.now(),
            LocalDateTime.now(),
            List.of());
    TalkRecord savedTalk = talkAdapter.save(talk, eventId);

    // When
    TalkRecord updatedTalk =
        new TalkRecord(
            savedTalk.id(),
            "Updated Title",
            "Updated description",
            45,
            2,
            Arrays.asList(speaker2Id),
            "de",
            "en",
            savedTalk.createdAt(),
            LocalDateTime.now(),
            List.of());
    TalkRecord result = talkAdapter.update(updatedTalk, eventId);

    // Then
    assertThat(result.title()).isEqualTo("Updated Title");
    assertThat(result.description()).isEqualTo("Updated description");
    assertThat(result.durationMinutes()).isEqualTo(45);
    assertThat(result.orderIndex()).isEqualTo(2);
    assertThat(result.speakerIds()).containsExactly(speaker2Id);
    assertThat(result.talkLanguage()).isEqualTo("de");
  }

  @Test
  void deleteById_shouldDeleteTalkAndRelatedData() {
    // Given
    TalkRecord talk =
        new TalkRecord(
            null,
            "Talk to Delete",
            "This will be deleted",
            30,
            1,
            Arrays.asList(speaker1Id, speaker2Id),
            "en",
            "en",
            LocalDateTime.now(),
            LocalDateTime.now(),
            List.of());
    TalkRecord savedTalk = talkAdapter.save(talk, eventId);

    // When
    boolean deleted = talkAdapter.deleteById(savedTalk.id());

    // Then
    assertThat(deleted).isTrue();
    Optional<TalkRecord> foundTalk = talkAdapter.findById(savedTalk.id());
    assertThat(foundTalk).isEmpty();

    // Verify speaker associations are deleted
    List<Long> speakerIds = talkAdapter.getSpeakerIds(savedTalk.id());
    assertThat(speakerIds).isEmpty();
  }

  @Test
  void findById_shouldReturnTalkWithAllData() {
    // Given
    List<TalkResourceRecord> resources =
        Arrays.asList(
            new TalkResourceRecord(
                null,
                null,
                TalkResourceRecord.ResourceType.VIDEO,
                "https://youtube.com/watch",
                "Recording",
                1,
                LocalDateTime.now(),
                LocalDateTime.now()));

    TalkRecord talk =
        new TalkRecord(
            null,
            "Complete Talk",
            "Talk with all data",
            60,
            1,
            Arrays.asList(speaker1Id, speaker2Id),
            "en",
            "de",
            LocalDateTime.now(),
            LocalDateTime.now(),
            resources);
    TalkRecord savedTalk = talkAdapter.save(talk, eventId);

    // When
    Optional<TalkRecord> foundTalk = talkAdapter.findById(savedTalk.id());

    // Then
    assertThat(foundTalk).isPresent();
    TalkRecord result = foundTalk.get();
    assertThat(result.id()).isEqualTo(savedTalk.id());
    assertThat(result.title()).isEqualTo("Complete Talk");
    assertThat(result.speakerIds()).containsExactlyInAnyOrder(speaker1Id, speaker2Id);
    assertThat(result.resources()).hasSize(1);
    assertThat(result.resources().get(0).resourceType())
        .isEqualTo(TalkResourceRecord.ResourceType.VIDEO);
  }

  @Test
  void findByEventId_shouldReturnAllTalksForEvent() {
    // Given
    TalkRecord talk1 =
        talkAdapter.save(
            new TalkRecord(
                null,
                "Talk 1",
                "First talk",
                30,
                1,
                Arrays.asList(speaker1Id),
                "en",
                "en",
                LocalDateTime.now(),
                LocalDateTime.now(),
                List.of()),
            eventId);

    TalkRecord talk2 =
        talkAdapter.save(
            new TalkRecord(
                null,
                "Talk 2",
                "Second talk",
                45,
                2,
                Arrays.asList(speaker2Id),
                "en",
                "en",
                LocalDateTime.now(),
                LocalDateTime.now(),
                List.of()),
            eventId);

    // When
    List<TalkRecord> talks = talkAdapter.findByEventId(eventId);

    // Then
    assertThat(talks).hasSize(2);
    assertThat(talks).extracting(TalkRecord::title).containsExactly("Talk 1", "Talk 2");
    assertThat(talks.get(0).orderIndex()).isLessThan(talks.get(1).orderIndex());
  }

  @Test
  void findBySpeakerId_shouldReturnAllTalksForSpeaker() {
    // Given
    TalkRecord talk1 =
        talkAdapter.save(
            new TalkRecord(
                null,
                "Speaker Talk 1",
                "First talk by speaker",
                30,
                1,
                Arrays.asList(speaker1Id),
                "en",
                "en",
                LocalDateTime.now(),
                LocalDateTime.now(),
                List.of()),
            eventId);

    TalkRecord talk2 =
        talkAdapter.save(
            new TalkRecord(
                null,
                "Speaker Talk 2",
                "Second talk by speaker",
                45,
                2,
                Arrays.asList(speaker1Id, speaker2Id),
                "en",
                "en",
                LocalDateTime.now(),
                LocalDateTime.now(),
                List.of()),
            eventId);

    TalkRecord talk3 =
        talkAdapter.save(
            new TalkRecord(
                null,
                "Other Speaker Talk",
                "Talk by different speaker",
                30,
                3,
                Arrays.asList(speaker2Id),
                "en",
                "en",
                LocalDateTime.now(),
                LocalDateTime.now(),
                List.of()),
            eventId);

    // When
    List<TalkRecord> speaker1Talks = talkAdapter.findBySpeakerId(speaker1Id);

    // Then
    assertThat(speaker1Talks).hasSize(2);
    assertThat(speaker1Talks)
        .extracting(TalkRecord::title)
        .containsExactlyInAnyOrder("Speaker Talk 1", "Speaker Talk 2");
  }

  @Test
  void assignSpeakers_shouldUpdateSpeakerAssociations() {
    // Given
    TalkRecord talk =
        talkAdapter.save(
            new TalkRecord(
                null,
                "Talk to Reassign",
                "Will change speakers",
                30,
                1,
                Arrays.asList(speaker1Id),
                "en",
                "en",
                LocalDateTime.now(),
                LocalDateTime.now(),
                List.of()),
            eventId);

    // When
    talkAdapter.assignSpeakers(talk.id(), Arrays.asList(speaker2Id));

    // Then
    List<Long> speakerIds = talkAdapter.getSpeakerIds(talk.id());
    assertThat(speakerIds).containsExactly(speaker2Id);
  }

  @Test
  void updateOrderPosition_shouldChangeOrderIndex() {
    // Given
    TalkRecord talk =
        talkAdapter.save(
            new TalkRecord(
                null,
                "Talk to Reorder",
                "Will change order",
                30,
                1,
                Arrays.asList(speaker1Id),
                "en",
                "en",
                LocalDateTime.now(),
                LocalDateTime.now(),
                List.of()),
            eventId);

    // When
    talkAdapter.updateOrderPosition(talk.id(), 5);

    // Then
    Optional<TalkRecord> updatedTalk = talkAdapter.findById(talk.id());
    assertThat(updatedTalk).isPresent();
    assertThat(updatedTalk.get().orderIndex()).isEqualTo(5);
  }

  @Test
  void reorderTalks_shouldUpdateMultipleTalkOrders() {
    // Given
    TalkRecord talk1 =
        talkAdapter.save(
            new TalkRecord(
                null,
                "Talk A",
                "First",
                30,
                1,
                List.of(),
                "en",
                "en",
                LocalDateTime.now(),
                LocalDateTime.now(),
                List.of()),
            eventId);

    TalkRecord talk2 =
        talkAdapter.save(
            new TalkRecord(
                null,
                "Talk B",
                "Second",
                30,
                2,
                List.of(),
                "en",
                "en",
                LocalDateTime.now(),
                LocalDateTime.now(),
                List.of()),
            eventId);

    TalkRecord talk3 =
        talkAdapter.save(
            new TalkRecord(
                null,
                "Talk C",
                "Third",
                30,
                3,
                List.of(),
                "en",
                "en",
                LocalDateTime.now(),
                LocalDateTime.now(),
                List.of()),
            eventId);

    // When - reverse the order
    talkAdapter.reorderTalks(eventId, Arrays.asList(talk3.id(), talk2.id(), talk1.id()));

    // Then
    List<TalkRecord> reorderedTalks = talkAdapter.findByEventId(eventId);
    assertThat(reorderedTalks).hasSize(3);
    assertThat(reorderedTalks.get(0).id()).isEqualTo(talk3.id());
    assertThat(reorderedTalks.get(1).id()).isEqualTo(talk2.id());
    assertThat(reorderedTalks.get(2).id()).isEqualTo(talk1.id());
  }

  @Test
  void findEventIdForTalk_shouldReturnCorrectEventId() {
    // Given
    TalkRecord talk =
        talkAdapter.save(
            new TalkRecord(
                null,
                "Event Talk",
                "Talk for event",
                30,
                1,
                List.of(),
                "en",
                "en",
                LocalDateTime.now(),
                LocalDateTime.now(),
                List.of()),
            eventId);

    // When
    Long foundEventId = talkAdapter.findEventIdForTalk(talk.id());

    // Then
    assertThat(foundEventId).isEqualTo(eventId);
  }

  @Test
  void findAll_shouldReturnAllTalks() {
    // Given
    talkAdapter.save(
        new TalkRecord(
            null,
            "Talk 1",
            "First",
            30,
            1,
            List.of(),
            "en",
            "en",
            LocalDateTime.now(),
            LocalDateTime.now(),
            List.of()),
        eventId);

    talkAdapter.save(
        new TalkRecord(
            null,
            "Talk 2",
            "Second",
            45,
            2,
            List.of(),
            "en",
            "en",
            LocalDateTime.now(),
            LocalDateTime.now(),
            List.of()),
        eventId);

    // When
    List<TalkRecord> allTalks = talkAdapter.findAll();

    // Then
    assertThat(allTalks).hasSize(2);
    assertThat(allTalks)
        .extracting(TalkRecord::title)
        .containsExactlyInAnyOrder("Talk 1", "Talk 2");
  }
}
