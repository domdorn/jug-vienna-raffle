# MeetupService Focused Refactoring Plan

## Current Issues

1. **UI directly uses JPA entities**: Several UI components directly use `Prize`, `Raffle`, and other entities
2. **Adapter layer uses JPA entities internally**: MeetupServiceAdapter manipulates JPA entities directly
3. **Domain logic in adapter layer**: Business logic should be in domain layer, not adapter layer

## Focused Refactoring Approach

### 1. Fix MeetupServiceAdapter

- Refactor `MeetupServiceAdapter` to implement the new methods added to `MeetupPort`
- Ensure it performs entity-to-record and record-to-entity conversion at boundaries
- Move domain logic from adapter layer to domain layer

### 2. Use Existing Domain Records

- Use existing domain records (`EventRecord`, `MemberRecord`, `ParticipantRecord`) directly in UI
- Only create form-specific records when UI needs differ from domain needs

### 3. Fix UI Components

Focus on these components in priority order:
1. `RaffleAdminView`: Replace Raffle entity with RaffleRecord
2. `PrizeTemplatesView`: Replace Prize/PrizeTemplate entities with domain records
3. `MasterDetailView`: Replace SamplePerson entity with a domain record

## Implementation Plan

### Step 1: Implement Missing Methods in MeetupServiceAdapter

```java
@Override
public Optional<EventRecord> getEventById(Long id) {
    return meetupEventRepository.findById(id)
        .map(Mapper::toEventRecord);
}

@Override
public EventRecord saveEvent(EventRecord event) {
    // Convert from domain record to JPA entity
    MeetupEvent entityToSave = meetupEventRepository.findById(event.id())
        .orElse(new MeetupEvent());
    
    // Update fields from domain record
    entityToSave.setMeetupId(event.meetupId());
    entityToSave.setTitle(event.title());
    entityToSave.setDescription(event.description());
    entityToSave.setDateTime(event.dateTime());
    entityToSave.setEventUrl(event.eventUrl());
    
    // Save entity and convert back to domain record
    MeetupEvent savedEntity = meetupEventRepository.save(entityToSave);
    return Mapper.toEventRecord(savedEntity);
}

// Similar implementations for other methods
```

### Step 2: Refactor UI Components to Use Domain Records

For each UI component:
1. Change imports to domain model records
2. Update bindings to use record accessor methods
3. Use application service methods to interface with domain layer
4. Create form-specific records only when needed

### Step 3: Eliminate Direct Repository Access

Replace any direct repository access in UI or services with calls to appropriate application services.

## Testing Strategy

After each component is refactored:
1. Run the application to verify UI functionality
2. Run the ArchUnit tests to verify architectural compliance
3. Fix any issues before moving to the next component

## Benefits

1. **Clean boundaries**: Each layer has clear responsibilities
2. **Testable domain logic**: Domain logic can be tested without infrastructure concerns
3. **Simplified UI components**: UI only deals with domain records
4. **Consistent approach**: Aligned with hexagonal architecture principles already in place