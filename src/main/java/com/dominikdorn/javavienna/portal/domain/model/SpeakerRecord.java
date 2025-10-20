package com.dominikdorn.javavienna.portal.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public record SpeakerRecord(
    Long id,
    String name,
    String bio,
    String profilePicUrl,
    UUID profileImageUuid,
    String linkedinUrl,
    String twitterHandle,
    String githubHandle,
    String websiteUrl,
    boolean active,
    LocalDateTime createdAt,
    LocalDateTime updatedAt) {

  public static SpeakerRecord createNew(String name, String bio, String profilePicUrl) {
    return new SpeakerRecord(
        null,
        name,
        bio,
        profilePicUrl,
        null,
        null,
        null,
        null,
        null,
        true,
        LocalDateTime.now(),
        LocalDateTime.now());
  }

  public SpeakerRecord withId(Long id) {
    return new SpeakerRecord(
        id,
        name,
        bio,
        profilePicUrl,
        profileImageUuid,
        linkedinUrl,
        twitterHandle,
        githubHandle,
        websiteUrl,
        active,
        createdAt,
        updatedAt);
  }

  public SpeakerRecord withUpdatedAt(LocalDateTime updatedAt) {
    return new SpeakerRecord(
        id,
        name,
        bio,
        profilePicUrl,
        profileImageUuid,
        linkedinUrl,
        twitterHandle,
        githubHandle,
        websiteUrl,
        active,
        createdAt,
        updatedAt);
  }

  public SpeakerRecord deactivate() {
    return new SpeakerRecord(
        id,
        name,
        bio,
        profilePicUrl,
        profileImageUuid,
        linkedinUrl,
        twitterHandle,
        githubHandle,
        websiteUrl,
        false,
        createdAt,
        LocalDateTime.now());
  }

  public String getDisplayName() {
    return name;
  }
}
