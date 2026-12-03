package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.dominikdorn.javavienna.portal.domain.model.ImageRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;

class SpeakerWriteJdbiAdapterIntegrationTest extends BaseJdbiIntegrationTest {

  @Autowired private SpeakerWriteJdbiAdapter speakerAdapter;

  @Autowired private ImageJdbiAdapter imageAdapter;

  @BeforeEach
  void setUp() {
    clearDatabase();
  }

  @Test
  void save_shouldCreateNewSpeaker() {
    // Given
    UUID profileImageUuid = UUID.randomUUID();
    SpeakerRecord speaker =
        new SpeakerRecord(
            null,
            "John Doe",
            "Passionate about Java and cloud technologies",
            "https://example.com/john.jpg",
            profileImageUuid,
            "https://linkedin.com/in/johndoe",
            "johndoe",
            "johndoe",
            "https://example.com",
            true,
            LocalDateTime.now(),
            LocalDateTime.now());

    // When
    SpeakerRecord savedSpeaker = speakerAdapter.save(speaker);

    // Then
    assertThat(savedSpeaker.id()).isNotNull();
    assertThat(savedSpeaker.name()).isEqualTo("John Doe");
    assertThat(savedSpeaker.bio()).isEqualTo("Passionate about Java and cloud technologies");
    assertThat(savedSpeaker.profilePicUrl()).isEqualTo("https://example.com/john.jpg");
    assertThat(savedSpeaker.profileImageUuid()).isEqualTo(profileImageUuid);
    assertThat(savedSpeaker.linkedinUrl()).isEqualTo("https://linkedin.com/in/johndoe");
    assertThat(savedSpeaker.twitterHandle()).isEqualTo("johndoe");
    assertThat(savedSpeaker.githubHandle()).isEqualTo("johndoe");
    assertThat(savedSpeaker.websiteUrl()).isEqualTo("https://example.com");
    assertThat(savedSpeaker.active()).isTrue();
  }

  @Test
  void update_shouldUpdateExistingSpeaker() {
    // Given
    SpeakerRecord speaker =
        new SpeakerRecord(
            null,
            "Original Name",
            "Original bio",
            null,
            null,
            null,
            null,
            null,
            null,
            true,
            LocalDateTime.now(),
            LocalDateTime.now());
    SpeakerRecord savedSpeaker = speakerAdapter.save(speaker);

    // When
    UUID newImageUuid = UUID.randomUUID();
    SpeakerRecord updatedSpeaker =
        new SpeakerRecord(
            savedSpeaker.id(),
            "Updated Name",
            "Updated bio with more details",
            "https://example.com/updated.jpg",
            newImageUuid,
            "https://linkedin.com/in/updated",
            "updated_handle",
            "updated",
            "https://updated-website.com",
            true,
            savedSpeaker.createdAt(),
            LocalDateTime.now());
    SpeakerRecord result = speakerAdapter.update(updatedSpeaker);

    // Then
    assertThat(result.id()).isEqualTo(savedSpeaker.id());
    assertThat(result.name()).isEqualTo("Updated Name");
    assertThat(result.bio()).isEqualTo("Updated bio with more details");
    assertThat(result.profilePicUrl()).isEqualTo("https://example.com/updated.jpg");
    assertThat(result.profileImageUuid()).isEqualTo(newImageUuid);
    assertThat(result.linkedinUrl()).isEqualTo("https://linkedin.com/in/updated");
    assertThat(result.twitterHandle()).isEqualTo("updated_handle");
    assertThat(result.githubHandle()).isEqualTo("updated");
    assertThat(result.websiteUrl()).isEqualTo("https://updated-website.com");
  }

  @Test
  void update_withNullOptionalFields_shouldNotThrow() {
    // Regression: the SPEAKER_UPDATED event was built with Map.of, which rejects null values, so
    // updating a speaker whose bio (or another optional field) is null threw an NPE ("store failed:
    // null" via the set-photo flow). A speaker with a null bio must update cleanly.
    SpeakerRecord speaker =
        new SpeakerRecord(
            null, "Nullable Fields", null, null, null, null, null, null, null, true,
            LocalDateTime.now(), LocalDateTime.now());
    SpeakerRecord saved = speakerAdapter.save(speaker);

    SpeakerRecord update =
        new SpeakerRecord(
            saved.id(), "Nullable Fields", null, null, null, "https://linkedin.com/in/x",
            null, null, null, true, saved.createdAt(), LocalDateTime.now());

    SpeakerRecord result = speakerAdapter.update(update);

    assertThat(result.id()).isEqualTo(saved.id());
    assertThat(result.bio()).isNull();
    assertThat(result.linkedinUrl()).isEqualTo("https://linkedin.com/in/x");
  }

  @Test
  void update_shouldThrowExceptionForNonExistentSpeaker() {
    // Given
    SpeakerRecord nonExistentSpeaker =
        new SpeakerRecord(
            9999L,
            "Non-existent",
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            true,
            LocalDateTime.now(),
            LocalDateTime.now());

    // When/Then
    assertThatThrownBy(() -> speakerAdapter.update(nonExistentSpeaker))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Speaker not found with id: 9999");
  }

  @Test
  void deleteById_shouldDeleteSpeaker() {
    // Given
    SpeakerRecord speaker =
        new SpeakerRecord(
            null,
            "To Delete",
            "Will be deleted",
            null,
            null,
            null,
            null,
            null,
            null,
            true,
            LocalDateTime.now(),
            LocalDateTime.now());
    SpeakerRecord savedSpeaker = speakerAdapter.save(speaker);

    // When
    boolean deleted = speakerAdapter.deleteById(savedSpeaker.id());

    // Then
    assertThat(deleted).isTrue();
    Optional<SpeakerRecord> found = speakerAdapter.findById(savedSpeaker.id());
    assertThat(found).isEmpty();
  }

  @Test
  void deactivate_shouldSetActiveToFalse() {
    // Given
    SpeakerRecord speaker =
        new SpeakerRecord(
            null,
            "Active Speaker",
            "Currently active",
            null,
            null,
            null,
            null,
            null,
            null,
            true,
            LocalDateTime.now(),
            LocalDateTime.now());
    SpeakerRecord savedSpeaker = speakerAdapter.save(speaker);

    // When
    speakerAdapter.deactivate(savedSpeaker.id());

    // Then
    Optional<SpeakerRecord> found = speakerAdapter.findById(savedSpeaker.id());
    assertThat(found).isPresent();
    assertThat(found.get().active()).isFalse();
  }

  @Test
  void findById_shouldReturnSpeaker() {
    // Given
    SpeakerRecord speaker =
        new SpeakerRecord(
            null,
            "Find Me",
            "Speaker to find",
            null,
            null,
            null,
            null,
            null,
            null,
            true,
            LocalDateTime.now(),
            LocalDateTime.now());
    SpeakerRecord savedSpeaker = speakerAdapter.save(speaker);

    // When
    Optional<SpeakerRecord> found = speakerAdapter.findById(savedSpeaker.id());

    // Then
    assertThat(found).isPresent();
    assertThat(found.get().name()).isEqualTo("Find Me");
  }

  @Test
  void findByName_shouldReturnSpeakerIgnoringCase() {
    // Given
    SpeakerRecord speaker =
        new SpeakerRecord(
            null,
            "UniQue NaMe",
            "Unique speaker",
            null,
            null,
            null,
            null,
            null,
            null,
            true,
            LocalDateTime.now(),
            LocalDateTime.now());
    speakerAdapter.save(speaker);

    // When
    Optional<SpeakerRecord> found1 = speakerAdapter.findByName("UniQue NaMe");
    Optional<SpeakerRecord> found2 = speakerAdapter.findByName("unique name");
    Optional<SpeakerRecord> found3 = speakerAdapter.findByName("UNIQUE NAME");

    // Then
    assertThat(found1).isPresent();
    assertThat(found2).isPresent();
    assertThat(found3).isPresent();
    assertThat(found1.get().name()).isEqualTo("UniQue NaMe");
  }

  @Test
  void findAll_shouldReturnAllSpeakersOrderedByName() {
    // Given
    speakerAdapter.save(
        new SpeakerRecord(
            null,
            "Zara",
            "Bio Z",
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
            "Bio A",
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
            "Bio B",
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
    List<SpeakerRecord> speakers = speakerAdapter.findAll();

    // Then
    assertThat(speakers).hasSize(3);
    assertThat(speakers).extracting(SpeakerRecord::name).containsExactly("Alice", "Bob", "Zara");
  }

  @Test
  void findByNameContaining_shouldReturnMatchingSpeakers() {
    // Given
    speakerAdapter.save(
        new SpeakerRecord(
            null,
            "John Doe",
            "John's bio",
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
            "Jane Smith",
            "Jane's bio",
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
            "Johnny Appleseed",
            "Johnny's bio",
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
    List<SpeakerRecord> johnnySpeakers = speakerAdapter.searchActive("john");

    // Then
    assertThat(johnnySpeakers).hasSize(2);
    assertThat(johnnySpeakers)
        .extracting(SpeakerRecord::name)
        .containsExactlyInAnyOrder("John Doe", "Johnny Appleseed");
  }

  @Test
  void findActive_shouldReturnOnlyActiveSpeakers() {
    // Given
    speakerAdapter.save(
        new SpeakerRecord(
            null,
            "Active 1",
            "Bio",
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
            "Active 2",
            "Bio",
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
                "Inactive 1",
                "Bio",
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
    List<SpeakerRecord> activeSpeakers = speakerAdapter.findAllActive();

    // Then
    assertThat(activeSpeakers).hasSize(2);
    assertThat(activeSpeakers)
        .extracting(SpeakerRecord::name)
        .containsExactlyInAnyOrder("Active 1", "Active 2");
    assertThat(activeSpeakers).noneMatch(s -> s.name().equals("Inactive 1"));
  }

  @Test
  void existsByName_shouldReturnTrueForExistingSpeaker() {
    // Given
    speakerAdapter.save(
        new SpeakerRecord(
            null,
            "Existing Speaker",
            "Bio",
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
    boolean exists1 = speakerAdapter.existsByName("Existing Speaker");
    boolean exists2 = speakerAdapter.existsByName("existing speaker"); // case insensitive
    boolean exists3 = speakerAdapter.existsByName("Non-existent Speaker");

    // Then
    assertThat(exists1).isTrue();
    assertThat(exists2).isTrue();
    assertThat(exists3).isFalse();
  }

  @Test
  void existsByNameAndNotId_shouldCheckUniqueNameExcludingId() {
    // Given
    SpeakerRecord speaker1 =
        speakerAdapter.save(
            new SpeakerRecord(
                null,
                "Speaker A",
                "Bio",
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
                "Speaker B",
                "Bio",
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
    boolean exists1 =
        speakerAdapter.existsByNameAndNotId("Speaker A", speaker1.id()); // same speaker
    boolean exists2 =
        speakerAdapter.existsByNameAndNotId("Speaker A", speaker2.id()); // different speaker
    boolean exists3 =
        speakerAdapter.existsByNameAndNotId("Speaker C", speaker1.id()); // non-existent name

    // Then
    assertThat(exists1).isFalse(); // same speaker, so not a duplicate
    assertThat(exists2).isTrue(); // different speaker with same name
    assertThat(exists3).isFalse(); // name doesn't exist
  }

  @Test
  void count_shouldReturnTotalSpeakerCount() {
    // Given
    speakerAdapter.save(
        new SpeakerRecord(
            null,
            "Speaker 1",
            "Bio",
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
            "Speaker 2",
            "Bio",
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
            "Speaker 3",
            "Bio",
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
    long count = speakerAdapter.findAll().size();

    // Then
    assertThat(count).isEqualTo(3);
  }

  @Test
  void updateProfileImageUuid_shouldUpdateOnlyImageUuid() {
    // Given
    SpeakerRecord speaker =
        speakerAdapter.save(
            new SpeakerRecord(
                null,
                "Speaker with Image",
                "Bio text",
                "https://example.com/old.jpg",
                null,
                "https://linkedin.com/speaker",
                "speaker_handle",
                "speaker",
                "https://speaker.com",
                true,
                LocalDateTime.now(),
                LocalDateTime.now()));

    // Create an image record using ImageJdbiAdapter
    UUID newImageUuid = UUID.randomUUID();
    ImageRecord imageRecord =
        new ImageRecord(
            null,
            newImageUuid,
            "test.jpg",
            "image/jpeg",
            1024L,
            800,
            600,
            "/images/test.jpg",
            null,
            null,
            Instant.now(),
            "test-user");
    imageAdapter.save(imageRecord);

    // When
    // Update the speaker with new profile image UUID
    SpeakerRecord updatedSpeaker =
        new SpeakerRecord(
            speaker.id(),
            speaker.name(),
            speaker.bio(),
            speaker.profilePicUrl(),
            newImageUuid,
            speaker.linkedinUrl(),
            speaker.twitterHandle(),
            speaker.githubHandle(),
            speaker.websiteUrl(),
            speaker.active(),
            speaker.createdAt(),
            LocalDateTime.now());
    speakerAdapter.update(updatedSpeaker);

    // Then
    Optional<SpeakerRecord> updated = speakerAdapter.findById(speaker.id());
    assertThat(updated).isPresent();
    assertThat(updated.get().profileImageUuid()).isEqualTo(newImageUuid);
    // Other fields remain unchanged
    assertThat(updated.get().name()).isEqualTo("Speaker with Image");
    assertThat(updated.get().profilePicUrl()).isEqualTo("https://example.com/old.jpg");
    assertThat(updated.get().linkedinUrl()).isEqualTo("https://linkedin.com/speaker");
  }
}
