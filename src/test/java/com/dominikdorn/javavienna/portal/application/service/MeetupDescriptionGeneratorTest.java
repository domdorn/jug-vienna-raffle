package com.dominikdorn.javavienna.portal.application.service;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("MeetupDescriptionGenerator Tests")
class MeetupDescriptionGeneratorTest {

    private MeetupDescriptionGenerator generator;
    
    @BeforeEach
    void setUp() {
        generator = new MeetupDescriptionGenerator();
    }
    
    @Test
    @DisplayName("Should generate description with single talk")
    void testGenerateDescriptionSingleTalk() {
        // Given
        OffsetDateTime eventStart = OffsetDateTime.of(2024, 3, 20, 18, 0, 0, 0, ZoneOffset.UTC);
        EventDraftRecord event = createTestEvent(eventStart, "Join us for an evening of Spring Boot!");
        
        TalkRecord talk = TalkRecord.createNew(
            "Spring Boot 3.0 Deep Dive",
            "Explore the latest features in Spring Boot 3.0",
            60,
            1,
            List.of(1L)
        );
        
        SpeakerRecord speaker = new SpeakerRecord(
            1L,
            "Jane Smith",
            "Jane is a Spring Framework committer with 10 years of experience.",
            "https://example.com/jane.jpg",
            "Spring Corp",
            "Senior Developer",
            "https://linkedin.com/jane",
            "@janesmith",
            "janesmith",
            "https://janesmith.com",
            true,
            LocalDateTime.now(),
            LocalDateTime.now()
        );
        
        // When
        String description = generator.generateDescription(event, List.of(talk), Map.of(1L, speaker));
        
        // Then
        assertThat(description).contains("Join us for an evening of Spring Boot!");
        assertThat(description).contains("Agenda:");
        assertThat(description).contains("18:00 doors open");
        assertThat(description).contains("18:20 organizational stuff");
        assertThat(description).contains("18:30 - 19:30 Spring Boot 3.0 Deep Dive - Jane Smith");
        assertThat(description).contains("19:40 Networking nearby");
        assertThat(description).contains("Spring Boot 3.0 Deep Dive");
        assertThat(description).contains("Explore the latest features in Spring Boot 3.0");
        assertThat(description).contains("About the Speaker");
        assertThat(description).contains("Jane Smith is Senior Developer at Spring Corp");
        assertThat(description).contains("Jane is a Spring Framework committer with 10 years of experience.");
    }
    
    @Test
    @DisplayName("Should generate description with multiple talks and pizza break")
    void testGenerateDescriptionMultipleTalks() {
        // Given
        OffsetDateTime eventStart = OffsetDateTime.of(2024, 3, 20, 18, 0, 0, 0, ZoneOffset.UTC);
        EventDraftRecord event = createTestEvent(eventStart, "");
        
        TalkRecord talk1 = TalkRecord.createNew(
            "Kotlin Coroutines",
            "Introduction to Kotlin coroutines",
            45,
            1,
            List.of(1L)
        );
        
        TalkRecord talk2 = TalkRecord.createNew(
            "Reactive Programming",
            "Building reactive applications",
            45,
            2,
            List.of(2L, 3L)
        );
        
        SpeakerRecord speaker1 = createSpeaker(1L, "John Doe", "Kotlin expert", "KotlinCo", "Lead Developer");
        SpeakerRecord speaker2 = createSpeaker(2L, "Alice Brown", "Reactive specialist", "ReactCorp", "Architect");
        SpeakerRecord speaker3 = createSpeaker(3L, "Bob Wilson", "Spring developer", "SpringCo", "Developer");
        
        Map<Long, SpeakerRecord> speakers = Map.of(
            1L, speaker1,
            2L, speaker2,
            3L, speaker3
        );
        
        // When
        String description = generator.generateDescription(event, List.of(talk1, talk2), speakers);
        
        // Then
        assertThat(description).contains("18:30 - 19:15 Kotlin Coroutines - John Doe");
        assertThat(description).contains("19:15 - 19:40 Pizza break");
        assertThat(description).contains("19:40 - 19:45 Raffle");
        assertThat(description).contains("19:45 - 20:30 Reactive Programming - Alice Brown, Bob Wilson");
        assertThat(description).contains("About the Speakers");
    }
    
    @Test
    @DisplayName("Should handle empty event description")
    void testGenerateDescriptionEmptyEventDescription() {
        // Given
        OffsetDateTime eventStart = OffsetDateTime.of(2024, 3, 20, 18, 0, 0, 0, ZoneOffset.UTC);
        EventDraftRecord event = createTestEvent(eventStart, null);
        
        // When
        String description = generator.generateDescription(event, List.of(), Map.of());
        
        // Then
        assertThat(description).doesNotContain("null");
        assertThat(description).contains("Agenda:");
        assertThat(description).contains("18:00 doors open");
    }
    
    @Test
    @DisplayName("Should handle talk without speakers")
    void testGenerateDescriptionTalkWithoutSpeakers() {
        // Given
        OffsetDateTime eventStart = OffsetDateTime.of(2024, 3, 20, 18, 0, 0, 0, ZoneOffset.UTC);
        EventDraftRecord event = createTestEvent(eventStart, "Test event");
        
        TalkRecord talk = TalkRecord.createNew(
            "Community Discussion",
            "Open discussion about Java trends",
            30,
            1,
            List.of()
        );
        
        // When
        String description = generator.generateDescription(event, List.of(talk), Map.of());
        
        // Then
        assertThat(description).contains("18:30 - 19:00 Community Discussion");
        assertThat(description).doesNotContain("About the Speaker");
    }
    
    @Test
    @DisplayName("Should handle speaker without company or title")
    void testGenerateDescriptionSpeakerMinimalInfo() {
        // Given
        OffsetDateTime eventStart = OffsetDateTime.of(2024, 3, 20, 18, 0, 0, 0, ZoneOffset.UTC);
        EventDraftRecord event = createTestEvent(eventStart, "Test event");
        
        TalkRecord talk = TalkRecord.createNew("Test Talk", "Description", 30, 1, List.of(1L));
        
        SpeakerRecord speaker = SpeakerRecord.createNew(
            "John Doe", "Bio text", null, null, null
        ).withId(1L);
        
        // When
        String description = generator.generateDescription(event, List.of(talk), Map.of(1L, speaker));
        
        // Then
        assertThat(description).contains("John Doe. Bio text");
        assertThat(description).doesNotContain(" is ");
        assertThat(description).doesNotContain(" at ");
    }
    
    private EventDraftRecord createTestEvent(OffsetDateTime startDateTime, String description) {
        return new EventDraftRecord(
            1L,
            "Test Event",
            description,
            startDateTime,
            "PT3H",
            "online",
            "https://zoom.us/test",
            null,
            null,
            EventDraftRecord.EventDraftStatus.READY_TO_PUBLISH,
            "PUBLISHED",
            null,
            true,
            null,
            List.of(),
            List.of(),
            List.of(),
            null,
            null,
            null,
            false,
            null,
            null,
            null,
            null,
            null,
            null,
            false,
            OffsetDateTime.now(),
            OffsetDateTime.now(),
            null,
            null,
            null, // meetupId
            EventDraftRecord.SyncStatus.NOT_SYNCED,
            null, // lastSyncedAt
            null, // token
            false, // prizesEnabled
            null, // raffleExecutedAt
            List.of(), // prizes
            List.of(), // talks
            List.of() // participants
        );
    }
    
    private SpeakerRecord createSpeaker(Long id, String name, String bio, String company, String title) {
        return new SpeakerRecord(
            id, name, bio, null, company, title, null, null, null, null, true,
            LocalDateTime.now(), LocalDateTime.now()
        );
    }
}