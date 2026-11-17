package com.dominikdorn.javavienna.portal.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

class TalkRecordTest {

  private static final java.time.Clock clock = java.time.Clock.systemDefaultZone();

  @Test
  void testTalkRecordCreation() {
    // Given
    Long id = 1L;
    String title = "Introduction to Spring Boot";
    String description = "A comprehensive overview of Spring Boot features";
    Integer durationMinutes = 45;
    Integer orderIndex = 1;
    List<Long> speakerIds = Arrays.asList(1L, 2L);
    LocalDateTime createdAt = LocalDateTime.now();
    LocalDateTime updatedAt = LocalDateTime.now();

    // When
    TalkRecord talk =
        new TalkRecord(
            id,
            title,
            description,
            durationMinutes,
            orderIndex,
            speakerIds,
            "en",
            "en",
            createdAt,
            updatedAt,
            Collections.emptyList());

    // Then
    assertEquals(id, talk.id());
    assertEquals(title, talk.title());
    assertEquals(description, talk.description());
    assertEquals(durationMinutes, talk.durationMinutes());
    assertEquals(orderIndex, talk.orderIndex());
    assertEquals(speakerIds, talk.speakerIds());
    assertEquals(createdAt, talk.createdAt());
    assertEquals(updatedAt, talk.updatedAt());
  }

  @Test
  void testCreateNewTalk() {
    // Given
    String title = "Microservices Architecture";
    String description = "Building scalable systems with microservices";
    Integer durationMinutes = 60;
    Integer orderIndex = 2;
    List<Long> speakerIds = Arrays.asList(3L);

    // When
    TalkRecord talk =
        TalkRecord.createNew(title, description, durationMinutes, orderIndex, speakerIds, clock);

    // Then
    assertNull(talk.id());
    assertEquals(title, talk.title());
    assertEquals(description, talk.description());
    assertEquals(durationMinutes, talk.durationMinutes());
    assertEquals(orderIndex, talk.orderIndex());
    assertEquals(speakerIds, talk.speakerIds());
    assertNotNull(talk.createdAt());
    assertNotNull(talk.updatedAt());
    assertEquals("en", talk.talkLanguage());
    assertEquals("en", talk.slidesLanguage());
  }

  @Test
  void testCreateNewTalkWithEmptySpeakers() {
    // Given
    String title = "Lightning Talk";
    String description = "Quick 5-minute talk";
    Integer durationMinutes = 5;
    Integer orderIndex = 3;
    List<Long> speakerIds = Collections.emptyList();

    // When
    TalkRecord talk =
        TalkRecord.createNew(title, description, durationMinutes, orderIndex, speakerIds, clock);

    // Then
    assertNull(talk.id());
    assertEquals(title, talk.title());
    assertEquals(description, talk.description());
    assertEquals(durationMinutes, talk.durationMinutes());
    assertEquals(orderIndex, talk.orderIndex());
    assertTrue(talk.speakerIds().isEmpty());
  }

  @Test
  void testWithId() {
    // Given
    TalkRecord original =
        TalkRecord.createNew("Test Talk", "Description", 30, 1, Arrays.asList(1L), clock);
    Long newId = 99L;

    // When
    TalkRecord withId = original.withId(newId);

    // Then
    assertEquals(newId, withId.id());
    assertEquals(original.title(), withId.title());
    assertEquals(original.description(), withId.description());
    assertEquals(original.durationMinutes(), withId.durationMinutes());
    assertEquals(original.orderIndex(), withId.orderIndex());
    assertEquals(original.speakerIds(), withId.speakerIds());
    assertEquals(original.createdAt(), withId.createdAt());
    assertEquals(original.updatedAt(), withId.updatedAt());
    assertEquals(original.talkLanguage(), withId.talkLanguage());
    assertEquals(original.slidesLanguage(), withId.slidesLanguage());
  }

  @Test
  void testWithUpdatedAt() {
    // Given
    TalkRecord original =
        TalkRecord.createNew("Test Talk", "Description", 30, 1, Arrays.asList(1L), clock);
    LocalDateTime newUpdatedAt = LocalDateTime.now().plusHours(1);

    // When
    TalkRecord updated = original.withUpdatedAt(newUpdatedAt);

    // Then
    assertEquals(newUpdatedAt, updated.updatedAt());
    assertEquals(original.id(), updated.id());
    assertEquals(original.title(), updated.title());
    assertEquals(original.createdAt(), updated.createdAt());
  }

  @Test
  void testWithOrderIndex() {
    // Given
    LocalDateTime createdAt = LocalDateTime.now().minusHours(2);
    TalkRecord original =
        new TalkRecord(
            1L,
            "Test Talk",
            "Description",
            30,
            1,
            Arrays.asList(1L),
            "en",
            "en",
            createdAt,
            createdAt,
            Collections.emptyList());
    Integer newOrderIndex = 5;

    // When
    TalkRecord reordered = original.withOrderIndex(newOrderIndex, clock);

    // Then
    assertEquals(newOrderIndex, reordered.orderIndex());
    assertEquals(original.id(), reordered.id());
    assertEquals(original.title(), reordered.title());
    assertEquals(original.speakerIds(), reordered.speakerIds());
    assertEquals(original.createdAt(), reordered.createdAt());
    assertTrue(reordered.updatedAt().isAfter(original.updatedAt()));
  }

  @Test
  void testTalkRecordEquality() {
    // Given
    LocalDateTime now = LocalDateTime.now();
    List<Long> speakers = Arrays.asList(1L, 2L);

    TalkRecord talk1 =
        new TalkRecord(
            1L,
            "Talk",
            "Description",
            45,
            1,
            speakers,
            "en",
            "en",
            now,
            now,
            Collections.emptyList());
    TalkRecord talk2 =
        new TalkRecord(
            1L,
            "Talk",
            "Description",
            45,
            1,
            speakers,
            "en",
            "en",
            now,
            now,
            Collections.emptyList());
    TalkRecord talk3 =
        new TalkRecord(
            2L,
            "Talk",
            "Description",
            45,
            1,
            speakers,
            "en",
            "en",
            now,
            now,
            Collections.emptyList());

    // Then
    assertEquals(talk1, talk2, "Equal talks should be equal");
    assertNotEquals(talk1, talk3, "Talks with different IDs should not be equal");
  }

  @Test
  void testTalkWithNullValues() {
    // Given
    TalkRecord talk =
        new TalkRecord(
            1L,
            "Minimal Talk",
            null,
            null,
            0,
            Collections.emptyList(),
            "en",
            "en",
            LocalDateTime.now(),
            LocalDateTime.now(),
            Collections.emptyList());

    // Then
    assertEquals("Minimal Talk", talk.title());
    assertNull(talk.description());
    assertNull(talk.durationMinutes());
    assertEquals(0, talk.orderIndex());
    assertTrue(talk.speakerIds().isEmpty());
  }
}
