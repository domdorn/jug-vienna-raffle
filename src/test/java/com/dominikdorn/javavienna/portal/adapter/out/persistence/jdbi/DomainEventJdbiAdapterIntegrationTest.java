package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import com.dominikdorn.javavienna.portal.domain.model.DomainEventRecord;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class DomainEventJdbiAdapterIntegrationTest extends BaseJdbiIntegrationTest {
    
    @Autowired
    private DomainEventJdbiAdapter domainEventAdapter;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @BeforeEach
    void setUp() {
        clearDatabase();
    }
    
    @Test
    void save_shouldCreateNewDomainEvent() {
        // Given
        Map<String, Object> eventData = Map.of(
            "speakerId", 123L,
            "name", "John Doe",
            "email", "john@example.com",
            "active", true
        );
        
        Map<String, Object> metadata = Map.of(
            "ipAddress", "192.168.1.1",
            "userAgent", "Mozilla/5.0"
        );
        
        DomainEventRecord event = new DomainEventRecord(
            null,
            DomainEventRecord.EventTypes.SPEAKER_CREATED,
            DomainEventRecord.AggregateTypes.SPEAKER,
            "123",
            eventData,
            metadata,
            "admin@example.com",
            OffsetDateTime.now()
        );
        
        // When
        DomainEventRecord savedEvent = domainEventAdapter.save(event);
        
        // Then
        assertThat(savedEvent.id()).isNotNull();
        assertThat(savedEvent.eventType()).isEqualTo(DomainEventRecord.EventTypes.SPEAKER_CREATED);
        assertThat(savedEvent.aggregateType()).isEqualTo(DomainEventRecord.AggregateTypes.SPEAKER);
        assertThat(savedEvent.aggregateId()).isEqualTo("123");
        assertThat(savedEvent.eventData()).containsEntry("speakerId", 123L);
        assertThat(savedEvent.eventData()).containsEntry("name", "John Doe");
        assertThat(savedEvent.metadata()).containsEntry("ipAddress", "192.168.1.1");
        assertThat(savedEvent.userId()).isEqualTo("admin@example.com");
    }
    
    @Test
    void save_shouldHandleNullMetadata() {
        // Given
        DomainEventRecord event = new DomainEventRecord(
            null,
            DomainEventRecord.EventTypes.COMPANY_CREATED,
            DomainEventRecord.AggregateTypes.COMPANY,
            "456",
            Map.of("companyName", "Tech Corp"),
            null, // no metadata
            "user@example.com",
            OffsetDateTime.now()
        );
        
        // When
        DomainEventRecord savedEvent = domainEventAdapter.save(event);
        
        // Then
        assertThat(savedEvent.id()).isNotNull();
        assertThat(savedEvent.metadata()).isNull();
    }
    
    @Test
    void findById_shouldReturnEvent() {
        // Given
        DomainEventRecord event = domainEventAdapter.save(new DomainEventRecord(
            null,
            DomainEventRecord.EventTypes.TALK_CREATED,
            DomainEventRecord.AggregateTypes.TALK,
            "789",
            Map.of("title", "Spring Boot Talk"),
            null,
            "speaker@example.com",
            OffsetDateTime.now()
        ));
        
        // When
        Optional<DomainEventRecord> found = domainEventAdapter.findById(event.id());
        
        // Then
        assertThat(found).isPresent();
        assertThat(found.get().eventType()).isEqualTo(DomainEventRecord.EventTypes.TALK_CREATED);
        assertThat(found.get().eventData()).containsEntry("title", "Spring Boot Talk");
    }
    
    @Test
    void findByAggregate_shouldReturnEventsInChronologicalOrder() {
        // Given
        OffsetDateTime baseTime = OffsetDateTime.now();
        
        domainEventAdapter.save(new DomainEventRecord(
            null, "SpeakerCreated", "Speaker", "100",
            Map.of("action", "create"), null, "admin", baseTime.minusHours(2)
        ));
        
        domainEventAdapter.save(new DomainEventRecord(
            null, "SpeakerUpdated", "Speaker", "100",
            Map.of("action", "update1"), null, "admin", baseTime.minusHours(1)
        ));
        
        domainEventAdapter.save(new DomainEventRecord(
            null, "SpeakerUpdated", "Speaker", "100",
            Map.of("action", "update2"), null, "admin", baseTime
        ));
        
        // Different aggregate - should not be included
        domainEventAdapter.save(new DomainEventRecord(
            null, "SpeakerCreated", "Speaker", "200",
            Map.of("action", "create"), null, "admin", baseTime
        ));
        
        // When
        List<DomainEventRecord> events = domainEventAdapter.findByAggregate("Speaker", "100");
        
        // Then
        assertThat(events).hasSize(3);
        assertThat(events.get(0).eventData()).containsEntry("action", "create");
        assertThat(events.get(1).eventData()).containsEntry("action", "update1");
        assertThat(events.get(2).eventData()).containsEntry("action", "update2");
    }
    
    @Test
    void findByEventType_shouldReturnAllEventsOfType() {
        // Given
        domainEventAdapter.save(new DomainEventRecord(
            null, "CompanyCreated", "Company", "1",
            Map.of("name", "Company 1"), null, "admin", OffsetDateTime.now()
        ));
        
        domainEventAdapter.save(new DomainEventRecord(
            null, "CompanyCreated", "Company", "2",
            Map.of("name", "Company 2"), null, "admin", OffsetDateTime.now()
        ));
        
        domainEventAdapter.save(new DomainEventRecord(
            null, "CompanyUpdated", "Company", "1",
            Map.of("name", "Company 1 Updated"), null, "admin", OffsetDateTime.now()
        ));
        
        // When
        List<DomainEventRecord> createdEvents = domainEventAdapter.findByEventType("CompanyCreated");
        
        // Then
        assertThat(createdEvents).hasSize(2);
        assertThat(createdEvents).allMatch(e -> e.eventType().equals("CompanyCreated"));
    }
    
    @Test
    void findByTimeRange_shouldReturnEventsInRange() {
        // Given
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime yesterday = now.minusDays(1);
        OffsetDateTime twoDaysAgo = now.minusDays(2);
        OffsetDateTime tomorrow = now.plusDays(1);
        
        domainEventAdapter.save(new DomainEventRecord(
            null, "Event1", "Test", "1", Map.of("when", "twoDaysAgo"),
            null, "user", twoDaysAgo
        ));
        
        domainEventAdapter.save(new DomainEventRecord(
            null, "Event2", "Test", "2", Map.of("when", "yesterday"),
            null, "user", yesterday
        ));
        
        domainEventAdapter.save(new DomainEventRecord(
            null, "Event3", "Test", "3", Map.of("when", "now"),
            null, "user", now
        ));
        
        // When
        List<DomainEventRecord> eventsInRange = domainEventAdapter.findByTimeRange(
            yesterday.minusHours(1), now.plusHours(1)
        );
        
        // Then
        assertThat(eventsInRange).hasSize(2);
        assertThat(eventsInRange).extracting(e -> e.eventData().get("when"))
            .containsExactlyInAnyOrder("yesterday", "now");
    }
    
    @Test
    void findByUserId_shouldReturnUserEvents() {
        // Given
        domainEventAdapter.save(new DomainEventRecord(
            null, "Action1", "Test", "1", Map.of(), null, "user1", OffsetDateTime.now()
        ));
        
        domainEventAdapter.save(new DomainEventRecord(
            null, "Action2", "Test", "2", Map.of(), null, "user1", OffsetDateTime.now()
        ));
        
        domainEventAdapter.save(new DomainEventRecord(
            null, "Action3", "Test", "3", Map.of(), null, "user2", OffsetDateTime.now()
        ));
        
        domainEventAdapter.save(new DomainEventRecord(
            null, "Action4", "Test", "4", Map.of(), null, null, OffsetDateTime.now()
        ));
        
        // When
        List<DomainEventRecord> user1Events = domainEventAdapter.findByUserId("user1");
        
        // Then
        assertThat(user1Events).hasSize(2);
        assertThat(user1Events).allMatch(e -> "user1".equals(e.userId()));
    }
    
    @Test
    void findRecent_shouldReturnMostRecentEvents() {
        // Given
        for (int i = 1; i <= 10; i++) {
            domainEventAdapter.save(new DomainEventRecord(
                null, "Event" + i, "Test", String.valueOf(i),
                Map.of("order", i), null, "user", 
                OffsetDateTime.now().plusSeconds(i)
            ));
        }
        
        // When
        List<DomainEventRecord> recent = domainEventAdapter.findRecent(5);
        
        // Then
        assertThat(recent).hasSize(5);
        // Should be in descending order by time (most recent first)
        assertThat(recent.get(0).eventData()).containsEntry("order", 10);
        assertThat(recent.get(4).eventData()).containsEntry("order", 6);
    }
    
    @Test
    void countByEventType_shouldReturnCorrectCount() {
        // Given
        domainEventAdapter.save(new DomainEventRecord(
            null, "TypeA", "Test", "1", Map.of(), null, "user", OffsetDateTime.now()
        ));
        
        domainEventAdapter.save(new DomainEventRecord(
            null, "TypeA", "Test", "2", Map.of(), null, "user", OffsetDateTime.now()
        ));
        
        domainEventAdapter.save(new DomainEventRecord(
            null, "TypeA", "Test", "3", Map.of(), null, "user", OffsetDateTime.now()
        ));
        
        domainEventAdapter.save(new DomainEventRecord(
            null, "TypeB", "Test", "4", Map.of(), null, "user", OffsetDateTime.now()
        ));
        
        // When
        long countA = domainEventAdapter.countByEventType("TypeA");
        long countB = domainEventAdapter.countByEventType("TypeB");
        long countC = domainEventAdapter.countByEventType("TypeC");
        
        // Then
        assertThat(countA).isEqualTo(3);
        assertThat(countB).isEqualTo(1);
        assertThat(countC).isEqualTo(0);
    }
    
    @Test
    void countByAggregate_shouldReturnCorrectCount() {
        // Given
        domainEventAdapter.save(new DomainEventRecord(
            null, "Created", "Speaker", "123", Map.of(), null, "user", OffsetDateTime.now()
        ));
        
        domainEventAdapter.save(new DomainEventRecord(
            null, "Updated", "Speaker", "123", Map.of(), null, "user", OffsetDateTime.now()
        ));
        
        domainEventAdapter.save(new DomainEventRecord(
            null, "Deleted", "Speaker", "123", Map.of(), null, "user", OffsetDateTime.now()
        ));
        
        domainEventAdapter.save(new DomainEventRecord(
            null, "Created", "Speaker", "456", Map.of(), null, "user", OffsetDateTime.now()
        ));
        
        // When
        long count123 = domainEventAdapter.countByAggregate("Speaker", "123");
        long count456 = domainEventAdapter.countByAggregate("Speaker", "456");
        long count789 = domainEventAdapter.countByAggregate("Speaker", "789");
        
        // Then
        assertThat(count123).isEqualTo(3);
        assertThat(count456).isEqualTo(1);
        assertThat(count789).isEqualTo(0);
    }
    
    @Test
    void shouldHandleComplexNestedEventData() {
        // Given
        Map<String, Object> complexData = Map.of(
            "speaker", Map.of(
                "id", 123L,
                "name", "John Doe",
                "skills", List.of("Java", "Spring", "Microservices")
            ),
            "company", Map.of(
                "id", 456L,
                "name", "Tech Corp"
            ),
            "metadata", Map.of(
                "version", 1,
                "timestamp", System.currentTimeMillis()
            )
        );
        
        DomainEventRecord event = new DomainEventRecord(
            null, "ComplexEvent", "Test", "1",
            complexData, null, "user", OffsetDateTime.now()
        );
        
        // When
        DomainEventRecord saved = domainEventAdapter.save(event);
        Optional<DomainEventRecord> retrieved = domainEventAdapter.findById(saved.id());
        
        // Then
        assertThat(retrieved).isPresent();
        Map<String, Object> speakerData = (Map<String, Object>) retrieved.get().eventData().get("speaker");
        assertThat(speakerData).containsEntry("name", "John Doe");
        assertThat(speakerData.get("skills")).isInstanceOf(List.class);
    }
}