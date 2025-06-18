package com.dominikdorn.javavienna.portal.domain.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class SpeakerRecordTest {

    @Test
    void testSpeakerRecordCreation() {
        // Given
        Long id = 1L;
        String name = "Jane Smith";
        String bio = "Experienced Java developer and speaker";
        String profilePicUrl = "https://example.com/profile.jpg";
        String company = "Tech Corp";
        String title = "Senior Software Engineer";
        String linkedinUrl = "https://linkedin.com/in/janesmith";
        String twitterHandle = "@janesmith";
        String githubHandle = "janesmith";
        String websiteUrl = "https://janesmith.com";
        boolean active = true;
        LocalDateTime createdAt = LocalDateTime.now();
        LocalDateTime updatedAt = LocalDateTime.now();

        // When
        SpeakerRecord speaker = new SpeakerRecord(
            id, name, bio, profilePicUrl, company, title,
            linkedinUrl, twitterHandle, githubHandle, websiteUrl,
            active, createdAt, updatedAt
        );

        // Then
        assertEquals(id, speaker.id());
        assertEquals(name, speaker.name());
        assertEquals(bio, speaker.bio());
        assertEquals(profilePicUrl, speaker.profilePicUrl());
        assertEquals(company, speaker.company());
        assertEquals(title, speaker.title());
        assertEquals(linkedinUrl, speaker.linkedinUrl());
        assertEquals(twitterHandle, speaker.twitterHandle());
        assertEquals(githubHandle, speaker.githubHandle());
        assertEquals(websiteUrl, speaker.websiteUrl());
        assertTrue(speaker.active());
        assertEquals(createdAt, speaker.createdAt());
        assertEquals(updatedAt, speaker.updatedAt());
    }

    @Test
    void testCreateNewSpeaker() {
        // Given
        String name = "John Doe";
        String bio = "Tech enthusiast";
        String profilePicUrl = "https://example.com/john.jpg";
        String company = "StartUp Inc";
        String title = "CTO";

        // When
        SpeakerRecord speaker = SpeakerRecord.createNew(name, bio, profilePicUrl, company, title);

        // Then
        assertNull(speaker.id());
        assertEquals(name, speaker.name());
        assertEquals(bio, speaker.bio());
        assertEquals(profilePicUrl, speaker.profilePicUrl());
        assertEquals(company, speaker.company());
        assertEquals(title, speaker.title());
        assertNull(speaker.linkedinUrl());
        assertNull(speaker.twitterHandle());
        assertNull(speaker.githubHandle());
        assertNull(speaker.websiteUrl());
        assertTrue(speaker.active());
        assertNotNull(speaker.createdAt());
        assertNotNull(speaker.updatedAt());
    }

    @Test
    void testWithId() {
        // Given
        SpeakerRecord original = SpeakerRecord.createNew(
            "Test Speaker", "Bio", "pic.jpg", "Company", "Title"
        );
        Long newId = 42L;

        // When
        SpeakerRecord withId = original.withId(newId);

        // Then
        assertEquals(newId, withId.id());
        assertEquals(original.name(), withId.name());
        assertEquals(original.bio(), withId.bio());
        assertEquals(original.active(), withId.active());
    }

    @Test
    void testWithUpdatedAt() {
        // Given
        SpeakerRecord original = SpeakerRecord.createNew(
            "Test Speaker", "Bio", "pic.jpg", "Company", "Title"
        );
        LocalDateTime newUpdatedAt = LocalDateTime.now().plusDays(1);

        // When
        SpeakerRecord updated = original.withUpdatedAt(newUpdatedAt);

        // Then
        assertEquals(newUpdatedAt, updated.updatedAt());
        assertEquals(original.name(), updated.name());
        assertEquals(original.createdAt(), updated.createdAt());
    }

    @Test
    void testDeactivate() {
        // Given
        SpeakerRecord activeSpeaker = new SpeakerRecord(
            1L, "Active Speaker", "Bio", null, "Company", "Title",
            null, null, null, null, true,
            LocalDateTime.now().minusDays(1), LocalDateTime.now().minusDays(1)
        );

        // When
        SpeakerRecord deactivated = activeSpeaker.deactivate();

        // Then
        assertFalse(deactivated.active());
        assertEquals(activeSpeaker.id(), deactivated.id());
        assertEquals(activeSpeaker.name(), deactivated.name());
        assertTrue(deactivated.updatedAt().isAfter(activeSpeaker.updatedAt()));
    }

    @Test
    void testGetDisplayNameWithCompany() {
        // Given
        SpeakerRecord speaker = new SpeakerRecord(
            1L, "Jane Doe", "Bio", null, "Tech Corp", "Engineer",
            null, null, null, null, true,
            LocalDateTime.now(), LocalDateTime.now()
        );

        // When
        String displayName = speaker.getDisplayName();

        // Then
        assertEquals("Jane Doe (Tech Corp)", displayName);
    }

    @Test
    void testGetDisplayNameWithoutCompany() {
        // Given
        SpeakerRecord speaker = new SpeakerRecord(
            1L, "John Smith", "Bio", null, null, "Developer",
            null, null, null, null, true,
            LocalDateTime.now(), LocalDateTime.now()
        );

        // When
        String displayName = speaker.getDisplayName();

        // Then
        assertEquals("John Smith", displayName);
    }

    @Test
    void testGetDisplayNameWithBlankCompany() {
        // Given
        SpeakerRecord speaker = new SpeakerRecord(
            1L, "Alice Johnson", "Bio", null, "   ", "Manager",
            null, null, null, null, true,
            LocalDateTime.now(), LocalDateTime.now()
        );

        // When
        String displayName = speaker.getDisplayName();

        // Then
        assertEquals("Alice Johnson", displayName);
    }

    @Test
    void testSpeakerRecordEquality() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        SpeakerRecord speaker1 = new SpeakerRecord(
            1L, "Speaker", "Bio", null, "Company", "Title",
            null, null, null, null, true, now, now
        );
        SpeakerRecord speaker2 = new SpeakerRecord(
            1L, "Speaker", "Bio", null, "Company", "Title",
            null, null, null, null, true, now, now
        );
        SpeakerRecord speaker3 = new SpeakerRecord(
            2L, "Speaker", "Bio", null, "Company", "Title",
            null, null, null, null, true, now, now
        );

        // Then
        assertEquals(speaker1, speaker2, "Equal speakers should be equal");
        assertNotEquals(speaker1, speaker3, "Speakers with different IDs should not be equal");
    }
}