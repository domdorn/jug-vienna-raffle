# MeetupService Hexagonal Architecture Refactoring Plan

## Current State Analysis

The MeetupService implementation currently violates hexagonal architecture principles in several ways:

1. It directly uses JPA entities instead of domain records
2. The adapter layer (MeetupServiceAdapter) is mixing domain logic with data access

The good news is that the application already has:
- Domain record definitions (EventRecord, MemberRecord, ParticipantRecord)
- A port interface (MeetupPort)
- An application service (MeetupApplicationService)
- Some mapping functionality in the Mapper class

## Refactoring Steps

### 1. Create Form Record Classes for UI

Create these new domain model records:
- `EventFormRecord`: For event details shown/edited in UI
- `MemberFormRecord`: For member details shown/edited in UI
- `ParticipantFormRecord`: For participant details shown/edited in UI

### 2. Fix MeetupServiceAdapter

The `MeetupServiceAdapter` needs to be refactored to:
- Only work with domain records internally
- Convert from/to JPA entities only at the boundaries
- Move all entity-specific code to appropriate converters or mappers

### 3. Update External Service Adapters

The MeetupService interface is well-designed as it uses records, but we need to:
- Ensure DevMeetupServiceImpl and KeycloakMeetupServiceImpl produce domain records
- Add converters between external API DTOs and domain records
- Remove any direct dependencies on JPA entities

### 4. Refactor the UI Components

Any UI components that directly use JPA entities should be updated to:
- Use the appropriate form records instead
- Work through the application service
- Remove direct repository access

### 5. Add Application Service Methods for UI

The MeetupApplicationService may need new methods to:
- Handle form submission from UI
- Convert between domain records and form records
- Provide UI-specific operations

## Target Architecture

```
┌────────────────┐     ┌────────────────┐     ┌─────────────────┐     ┌────────────────┐
│                │     │                │     │                 │     │                │
│   UI Layer     │────▶│  Application   │────▶│  Domain Layer   │────▶│ Infrastructure │
│  (Form Records)│     │    Service     │     │  (Domain Port)  │     │    Layer       │
│                │     │                │     │                 │     │                │
└────────────────┘     └────────────────┘     └─────────────────┘     └────────────────┘
                                                      │
                                                      │
                                                      ▼
                                           ┌─────────────────┐
                                           │                 │
                                           │    Adapter      │
                                           │    Layer        │
                                           │                 │
                                           └─────────────────┘
```

## Expected Benefits

1. **Clear Separation**: Each layer has its own data models
2. **Testability**: Domain logic can be tested without infrastructure concerns
3. **Flexibility**: External services can be replaced without affecting domain logic
4. **Maintainability**: Code is organized by responsibility, not by technology

## Implementation Priority

1. First, finalize the domain model and port interfaces
2. Next, implement proper adapters for domain persistence
3. Then, create form records and update UI components
4. Finally, ensure application services handle the conversions

This refactoring will align the MeetupService with the same hexagonal architecture patterns already implemented for the RaffleService, maintaining consistency across the application.