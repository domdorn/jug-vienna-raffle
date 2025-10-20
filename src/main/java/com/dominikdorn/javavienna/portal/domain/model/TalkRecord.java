package com.dominikdorn.javavienna.portal.domain.model;

import java.time.LocalDateTime;
import java.util.List;

public record TalkRecord(
    Long id,
    String title,
    String description,
    Integer durationMinutes,
    Integer orderIndex,
    List<Long> speakerIds,
    String talkLanguage, // Language of the talk (e.g., "en", "de")
    String slidesLanguage, // Language of the slides (e.g., "en", "de")
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    List<TalkResourceRecord> resources // Dynamic resources
    ) {

  public static TalkRecord createNew(
      String title,
      String description,
      Integer durationMinutes,
      Integer orderIndex,
      List<Long> speakerIds) {
    return new TalkRecord(
        null,
        title,
        description,
        durationMinutes,
        orderIndex,
        speakerIds,
        "en", // Default to English
        "en", // Default to English
        LocalDateTime.now(),
        LocalDateTime.now(),
        List.of() // Empty resources list
        );
  }

  public TalkRecord withId(Long id) {
    return new TalkRecord(
        id,
        title,
        description,
        durationMinutes,
        orderIndex,
        speakerIds,
        talkLanguage,
        slidesLanguage,
        createdAt,
        updatedAt,
        resources);
  }

  public TalkRecord withUpdatedAt(LocalDateTime updatedAt) {
    return new TalkRecord(
        id,
        title,
        description,
        durationMinutes,
        orderIndex,
        speakerIds,
        talkLanguage,
        slidesLanguage,
        createdAt,
        updatedAt,
        resources);
  }

  public TalkRecord withOrderIndex(Integer orderIndex) {
    return new TalkRecord(
        id,
        title,
        description,
        durationMinutes,
        orderIndex,
        speakerIds,
        talkLanguage,
        slidesLanguage,
        createdAt,
        LocalDateTime.now(),
        resources);
  }

  public TalkRecord withResources(List<TalkResourceRecord> resources) {
    return new TalkRecord(
        id,
        title,
        description,
        durationMinutes,
        orderIndex,
        speakerIds,
        talkLanguage,
        slidesLanguage,
        createdAt,
        LocalDateTime.now(),
        resources);
  }

  public TalkRecord withLanguages(String talkLanguage, String slidesLanguage) {
    return new TalkRecord(
        id,
        title,
        description,
        durationMinutes,
        orderIndex,
        speakerIds,
        talkLanguage,
        slidesLanguage,
        createdAt,
        LocalDateTime.now(),
        resources);
  }
}
