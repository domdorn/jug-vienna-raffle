# Use Case Refactoring Plan

## Overview
Refactor the entire application from generic CRUD services to use-case-specific services. Each use case will have exactly one method that returns precisely what the view needs, removing all business logic from the view layer.

## Principles
1. One use case = One service interface with one method
2. Each method returns a specific DTO/record for that use case
3. All business logic moves from views to use case implementations
4. Views become purely presentational - no data fetching logic
5. Use cases handle all data aggregation and transformation
6. Delete generic services after migration

## Identified Use Cases

### Event Management
1. **DisplayEventListUseCase**
   - Input: FilterCriteria (upcoming/past/all)
   - Output: EventListViewData (events with talk counts, speaker counts)

2. **DisplayEventDetailUseCase**
   - Input: Long eventId
   - Output: EventDetailViewData (event, talks with speakers, companies, badges, resources)

3. **DisplayAdminEventListUseCase**
   - Input: none
   - Output: AdminEventListViewData (consolidated view data)

4. **EditEventUseCase**
   - Input: Long eventId (nullable)
   - Output: EventEditFormData (event data, available venues, etc.)

5. **SaveEventUseCase**
   - Input: SaveEventCommand
   - Output: EventSaveResult

6. **ManageEventTalksUseCase**
   - Input: Long eventId
   - Output: EventTalksManagementData

7. **GenerateEventDescriptionUseCase**
   - Input: Long eventId
   - Output: String (generated description)

### Speaker Management
8. **DisplaySpeakerListUseCase**
   - Input: FilterCriteria (active/all)
   - Output: SpeakerListViewData (speakers with talk counts, companies)

9. **DisplaySpeakerDetailUseCase**
   - Input: Long speakerId
   - Output: SpeakerDetailViewData (profile, talks, events, companies, badges)

10. **EditSpeakerUseCase**
    - Input: Long speakerId (nullable)
    - Output: SpeakerEditFormData (speaker, available companies, badges)

11. **SaveSpeakerUseCase**
    - Input: SaveSpeakerCommand
    - Output: SpeakerSaveResult

12. **SearchSpeakersUseCase**
    - Input: String searchTerm
    - Output: List<SpeakerSearchResult>

### Company Management
13. **DisplayCompanyListUseCase**
    - Input: FilterCriteria (all/sponsors)
    - Output: CompanyListViewData (companies with speaker counts, talk counts)

14. **DisplayCompanyDetailUseCase**
    - Input: Long companyId
    - Output: CompanyDetailViewData (company, current/past speakers with employment period talks)

15. **EditCompanyUseCase**
    - Input: Long companyId (nullable)
    - Output: CompanyEditFormData

16. **SaveCompanyUseCase**
    - Input: SaveCompanyCommand
    - Output: CompanySaveResult

### Talk Management
17. **EditTalkUseCase**
    - Input: Long talkId (nullable), Long eventId
    - Output: TalkEditFormData (talk, available speakers, resources)

18. **SaveTalkUseCase**
    - Input: SaveTalkCommand
    - Output: TalkSaveResult

19. **ReorderTalksUseCase**
    - Input: ReorderTalksCommand
    - Output: void

### Prize & Raffle Management
20. **ManageEventPrizesUseCase**
    - Input: Long eventId
    - Output: PrizeManagementData

21. **SavePrizeUseCase**
    - Input: SavePrizeCommand
    - Output: PrizeSaveResult

22. **ExecuteRaffleUseCase**
    - Input: Long eventId
    - Output: RaffleResult

### Participant Management
23. **ManageEventParticipantsUseCase**
    - Input: Long eventId
    - Output: ParticipantManagementData

24. **ImportParticipantsUseCase**
    - Input: ImportParticipantsCommand
    - Output: ImportResult

25. **UpdateParticipantStatusUseCase**
    - Input: UpdateParticipantCommand
    - Output: void

### Admin Dashboard
26. **DisplayAdminDashboardUseCase**
    - Input: none
    - Output: AdminDashboardData (stats, recent events, etc.)

## Refactoring Steps

### Phase 1: Create Use Case Infrastructure
1. Create base use case interface
2. Create common DTOs/records
3. Set up use case package structure

### Phase 2: Event Use Cases
1. Implement DisplayEventListUseCase
2. Refactor EventsView
3. Implement DisplayEventDetailUseCase
4. Refactor EventDetailView
5. Implement admin event use cases
6. Refactor admin event views

### Phase 3: Speaker Use Cases
1. Implement speaker display use cases
2. Refactor speaker views
3. Implement speaker edit use cases
4. Refactor speaker dialogs

### Phase 4: Company Use Cases
1. Implement company display use cases
2. Refactor company views
3. Implement company edit use cases
4. Refactor company dialogs

### Phase 5: Talk Management Use Cases
1. Implement talk use cases
2. Refactor TalkDialog and TalkListComponent

### Phase 6: Prize & Participant Use Cases
1. Implement prize management use cases
2. Implement participant use cases
3. Refactor corresponding views

### Phase 7: Cleanup
1. Remove generic application services
2. Remove unused code
3. Update tests
4. Ensure all views are purely presentational

## Testing Strategy
- Run tests after each major refactoring
- Create integration tests for new use cases
- Ensure no data is deleted from database
- Verify all functionality works as before

## Commit Strategy
- Commit after each use case implementation
- Commit after each view refactoring
- Always run tests before committing
- Use descriptive commit messages