# Use Case Refactoring Progress

## Completed Use Cases

### Event Use Cases
- ✅ **DisplayEventListUseCase** - Shows list of events for public view
  - Implementation: `DisplayEventListUseCaseImpl`
  - DTO: `EventListViewData`
  - Refactored View: `EventsView`
  
- ✅ **DisplayEventDetailUseCase** - Shows detailed event information
  - Implementation: `DisplayEventDetailUseCaseImpl`
  - DTO: `EventDetailViewData`
  - Refactored View: `EventDetailView`

### Speaker Use Cases
- ✅ **DisplaySpeakerListUseCase** - Shows list of speakers
  - Implementation: `DisplaySpeakerListUseCaseImpl`
  - DTO: `SpeakerListViewData`
  - Refactored View: `SpeakersView`
  
- ✅ **DisplaySpeakerDetailUseCase** - Shows detailed speaker information
  - Implementation: `DisplaySpeakerDetailUseCaseImpl`
  - DTO: `SpeakerDetailViewData`
  - Refactored View: `SpeakerDetailView`

### Admin Event Use Cases
- ✅ **DisplayEventListAdminUseCase** - Shows admin event list
  - Implementation: `DisplayEventListAdminUseCaseImpl`
  - DTO: `EventListAdminViewData`
  - Refactored View: `EventsConsolidatedView`
  
- ✅ **DuplicateEventUseCase** - Duplicates an event
  - Implementation: `DuplicateEventUseCaseImpl`
  - Result DTO: `DuplicateEventUseCase.Result`
  - Refactored View: `EventsConsolidatedView`

## Remaining Use Cases

### Admin Event Use Cases
- [ ] PublishEventToMeetupUseCase
- [ ] SyncEventWithMeetupUseCase
- [ ] ImportMeetupEventUseCase

### Admin Speaker Use Cases
- [ ] DisplaySpeakerListAdminUseCase
- [ ] CreateSpeakerUseCase
- [ ] UpdateSpeakerUseCase
- [ ] DeleteSpeakerUseCase
- [ ] ManageSpeakerBadgesUseCase

### Admin Company Use Cases
- [ ] DisplayCompanyListAdminUseCase
- [ ] CreateCompanyUseCase
- [ ] UpdateCompanyUseCase
- [ ] DeleteCompanyUseCase
- [ ] ManageSpeakerCompanyUseCase

### Admin Talk Use Cases
- [ ] DisplayTalkListUseCase
- [ ] CreateTalkUseCase
- [ ] UpdateTalkUseCase
- [ ] DeleteTalkUseCase
- [ ] ReorderTalksUseCase
- [ ] AssignSpeakersToTalkUseCase

### Admin Prize/Raffle Use Cases
- [ ] DisplayPrizeListUseCase
- [ ] CreatePrizeUseCase
- [ ] UpdatePrizeUseCase
- [ ] DeletePrizeUseCase
- [ ] RunRaffleUseCase
- [ ] ManageRaffleParticipantsUseCase

### Admin Location Use Cases
- [ ] DisplayLocationListUseCase
- [ ] CreateLocationUseCase
- [ ] UpdateLocationUseCase
- [ ] DeleteLocationUseCase

### Admin Sponsorship Use Cases
- [ ] DisplaySponsorshipListUseCase
- [ ] CreateSponsorshipUseCase
- [ ] UpdateSponsorshipUseCase
- [ ] DeleteSponsorshipUseCase

## Architecture Notes

### Completed Refactoring Pattern
1. Each use case has a single responsibility
2. Use cases return DTOs specific to view needs
3. Views are purely presentational - no business logic
4. All data aggregation happens in use case implementations
5. Generic application services are being replaced by focused use cases

### Key Improvements
- Views no longer depend on multiple application services
- Data is pre-aggregated, reducing view complexity
- Clear separation between presentation and business logic
- Type-safe DTOs prevent data structure mismatches
- Easier to test individual use cases

### Next Steps
1. Complete admin event use cases
2. Refactor EventsConsolidatedView to use new use cases
3. Continue with other admin views in order of complexity
4. Delete generic application services after all views are migrated