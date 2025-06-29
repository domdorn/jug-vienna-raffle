# Event Sourcing Implementation

This document describes the event sourcing implementation in the JUG Vienna Raffle application.

## Overview

The application implements a simplified event sourcing pattern where:
1. **Domain Events** are captured as an audit log of all actions performed in the system
2. **Event Replay** functionality can recreate the database state from the audit log
3. All write operations publish domain events that can be used for:
   - Audit trail and compliance
   - Testing by replaying events
   - Debugging by understanding the sequence of operations
   - Future event-driven features

## Architecture

### Domain Events

Domain events are stored in the `domain_event` table with the following structure:
- `event_type`: The type of event (e.g., SpeakerCreated, CompanyUpdated)
- `aggregate_type`: The type of aggregate (e.g., Speaker, Company, Event)
- `aggregate_id`: The ID of the aggregate instance
- `event_data`: JSON data containing the event details
- `metadata`: Optional JSON metadata
- `user_id`: The user who triggered the event
- `occurred_at`: When the event occurred

### Event Types

The system tracks the following event types:

#### Speaker Events
- `SpeakerCreated`: New speaker added to the system
- `SpeakerUpdated`: Speaker details modified
- `SpeakerDeleted`: Speaker removed
- `SpeakerActivated`: Speaker marked as active
- `SpeakerDeactivated`: Speaker marked as inactive
- `SpeakerImageUpdated`: Speaker profile image changed
- `SpeakerAssignedToCompany`: Speaker linked to a company

#### Company Events
- `CompanyCreated`: New company added
- `CompanyUpdated`: Company details modified
- `CompanyDeleted`: Company removed

#### Talk Events
- `TalkCreated`: New talk added to an event
- `TalkUpdated`: Talk details modified
- `TalkDeleted`: Talk removed
- `TalkSpeakersAssigned`: Speakers assigned to a talk
- `TalkResourceAdded`: Resource added to a talk
- `TalkResourceRemoved`: Resource removed from a talk
- `TalkReordered`: Talk order changed within an event

#### Event Events (Meetup Events)
- `EventCreated`: New event created
- `EventUpdated`: Event details modified
- `EventPublished`: Event published to Meetup
- `EventCancelled`: Event cancelled
- `EventCompleted`: Event marked as completed
- `EventSyncedFromMeetup`: Event data synchronized from Meetup

#### Location Events
- `LocationCreated`: New location added
- `LocationUpdated`: Location details modified
- `LocationSetAsDefault`: Location marked as default
- `LocationDeleted`: Location removed

## Key Components

### 1. DomainEventRecord
The core domain model representing an event:
```java
public record DomainEventRecord(
    Long id,
    String eventType,
    String aggregateType,
    String aggregateId,
    Map<String, Object> eventData,
    Map<String, Object> metadata,
    String userId,
    OffsetDateTime occurredAt
)
```

### 2. DomainEventService
Service responsible for publishing events:
```java
@Service
public class DomainEventService {
    public void publishEvent(String eventType, String aggregateType, 
                           String aggregateId, Map<String, Object> eventData) {
        // Creates and saves domain event
    }
}
```

### 3. EventReplayService
Service that can replay events to recreate database state:
```java
@Service
public class EventReplayService {
    public void replayEvent(DomainEventRecord event) {
        // Replays a single event
    }
    
    public void replayEvents(List<DomainEventRecord> events) {
        // Replays multiple events in order
    }
    
    public void replayAggregateEvents(String aggregateType, String aggregateId) {
        // Replays all events for a specific aggregate
    }
}
```

### 4. Adapter Integration
All write adapters publish domain events:
- `SpeakerWriteJdbiAdapter`: Publishes speaker-related events
- `CompanyWriteJdbiAdapter`: Publishes company-related events
- `TalkWriteJdbiAdapter`: Publishes talk-related events
- `EventWriteJdbiAdapter`: Publishes event-related events
- `LocationJdbiAdapter`: Publishes location-related events

## Usage

### Publishing Events

Events are automatically published when write operations occur:

```java
// When creating a speaker
SpeakerRecord speaker = speakerWritePort.save(newSpeaker);
// Automatically publishes SpeakerCreated event

// When updating a company
CompanyRecord company = companyWritePort.update(existingCompany);
// Automatically publishes CompanyUpdated event
```

### Replaying Events

To recreate state from events:

```java
// Replay all events for a speaker
eventReplayService.replayAggregateEvents("Speaker", "123");

// Replay a specific event
DomainEventRecord event = domainEventPort.findById(eventId);
eventReplayService.replayEvent(event);

// Replay events from a time range
List<DomainEventRecord> events = domainEventPort.findByTimeRange(from, to);
eventReplayService.replayEvents(events);
```

### Testing with Events

The event sourcing pattern is particularly useful for testing:

```java
@Test
void testComplexScenario() {
    // Create test data using domain events
    DomainEventRecord speakerCreated = DomainEventRecord.speakerCreated(
        1L, Map.of("name", "John Doe", "active", true), "test"
    );
    domainEventService.save(speakerCreated);
    
    // Replay to create actual data
    eventReplayService.replayEvent(speakerCreated);
    
    // Test your business logic
    // ...
}
```

## Benefits

1. **Complete Audit Trail**: Every change is tracked with who made it and when
2. **Debugging**: Can see the exact sequence of operations that led to current state
3. **Testing**: Can easily create complex test scenarios by replaying events
4. **Recovery**: Can rebuild state from events if needed
5. **Event-Driven Features**: Foundation for future event-driven functionality

## Limitations

1. **Not Full Event Sourcing**: The current state is still stored in traditional tables
2. **No Event Store**: Events are stored in a regular PostgreSQL table
3. **No Snapshots**: Full replay might be slow for large datasets
4. **Manual Replay**: Event replay must be triggered manually

## Future Enhancements

1. **Automatic Replay**: Add ability to automatically replay events on startup
2. **Event Versioning**: Support for evolving event schemas
3. **Snapshots**: Periodic snapshots to speed up replay
4. **Event Projections**: Create read models from events
5. **Event Streaming**: Stream events to external systems
6. **CQRS**: Separate command and query models

## Database Schema

```sql
CREATE TABLE domain_event (
    id BIGSERIAL PRIMARY KEY,
    event_type VARCHAR(255) NOT NULL,
    aggregate_type VARCHAR(255) NOT NULL,
    aggregate_id VARCHAR(255) NOT NULL,
    event_data JSONB NOT NULL,
    metadata JSONB,
    user_id VARCHAR(255),
    occurred_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for efficient querying
CREATE INDEX idx_domain_event_aggregate ON domain_event(aggregate_type, aggregate_id);
CREATE INDEX idx_domain_event_type ON domain_event(event_type);
CREATE INDEX idx_domain_event_occurred_at ON domain_event(occurred_at);
CREATE INDEX idx_domain_event_user_id ON domain_event(user_id);
```

## Security Considerations

1. **Sensitive Data**: Be careful not to store sensitive data in events
2. **GDPR Compliance**: Consider data retention policies for events
3. **Access Control**: Limit who can view the audit log
4. **Event Tampering**: Events should be immutable once created