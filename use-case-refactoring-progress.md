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

- ✅ **PublishEventToMeetupUseCase** - Publishes event to Meetup
  - Implementation: `PublishEventToMeetupUseCaseImpl`
  - Result DTO: `PublishEventToMeetupUseCase.Result`
  - Refactored View: `EventsConsolidatedView`

- ✅ **SyncEventWithMeetupUseCase** - Syncs event with Meetup
  - Implementation: `SyncEventWithMeetupUseCaseImpl`
  - Result DTO: `SyncEventWithMeetupUseCase.Result`
  - Refactored View: `EventsConsolidatedView`

- ✅ **ImportMeetupEventUseCase** - Imports event from Meetup
  - Implementation: `ImportMeetupEventUseCaseImpl`
  - Result DTO: `ImportMeetupEventUseCase.Result`
  - Note: Used by `MeetupImportDialog` (not refactored yet)

## Remaining Use Cases

### Admin Speaker Use Cases
- [x] DisplaySpeakerListAdminUseCase - Shows admin speaker list
  - Implementation: `DisplaySpeakerListAdminUseCaseImpl`
  - DTO: `SpeakerListAdminViewData`
  - Refactored View: `SpeakerView`
- [x] CreateSpeakerUseCase - Creates new speaker
  - Implementation: `CreateSpeakerUseCaseImpl`
  - Result DTO: `CreateSpeakerUseCase.Result`
  - Refactored View: `SpeakerView`
- [x] UpdateSpeakerUseCase - Updates speaker details
  - Implementation: `UpdateSpeakerUseCaseImpl`
  - Result DTO: `UpdateSpeakerUseCase.Result`
  - Refactored View: `SpeakerView`
- [x] DeleteSpeakerUseCase - Deactivates speaker
  - Implementation: `DeleteSpeakerUseCaseImpl`
  - Result DTO: `DeleteSpeakerUseCase.Result`
  - Refactored View: `SpeakerView`
- [x] ManageSpeakerBadgesUseCase - Manages speaker badges
  - Implementation: `ManageSpeakerBadgesUseCaseImpl`
  - Result DTO: `ManageSpeakerBadgesUseCase.Result`
  - Refactored View: `SpeakerView`

### Admin Company Use Cases
- [x] DisplayCompanyListAdminUseCase - Shows admin company list
  - Implementation: `DisplayCompanyListAdminUseCaseImpl`
  - DTO: `CompanyListAdminViewData`
  - Refactored View: `CompaniesView`
- [x] CreateCompanyUseCase - Creates new company
  - Implementation: `CreateCompanyUseCaseImpl`
  - Result DTO: `CreateCompanyUseCase.Result`
  - Refactored View: `CompaniesView`
- [x] UpdateCompanyUseCase - Updates company details
  - Implementation: `UpdateCompanyUseCaseImpl`
  - Result DTO: `UpdateCompanyUseCase.Result`
  - Refactored View: `CompaniesView`
- [x] DeleteCompanyUseCase - Deletes company
  - Implementation: `DeleteCompanyUseCaseImpl`
  - Result DTO: `DeleteCompanyUseCase.Result`
  - Refactored View: `CompaniesView`
- [x] ManageSpeakerCompanyUseCase - Manages speaker-company relationships
  - Implementation: `ManageSpeakerCompanyUseCaseImpl`
  - Result DTO: `ManageSpeakerCompanyUseCase.Result`
  - Note: Not yet integrated in views

### Admin Talk Use Cases
- ✅ **DisplayTalkListUseCase** - Shows talk list for an event
  - Implementation: `DisplayTalkListUseCaseImpl`
  - DTO: `TalkListAdminViewData`
  - Refactored Views: `TalkListComponent`, `EventDetailView`
- ✅ **CreateTalkUseCase** - Creates new talk
  - Implementation: `CreateTalkUseCaseImpl`
  - Result DTO: `CreateTalkUseCase.Result`
  - Refactored View: `TalkListComponent`
- ✅ **UpdateTalkUseCase** - Updates talk details
  - Implementation: `UpdateTalkUseCaseImpl`
  - Result DTO: `UpdateTalkUseCase.Result`
  - Refactored View: `TalkListComponent`
- ✅ **DeleteTalkUseCase** - Deletes talk
  - Implementation: `DeleteTalkUseCaseImpl`
  - Result DTO: `DeleteTalkUseCase.Result`
  - Refactored View: `TalkListComponent`
- ✅ **ReorderTalksUseCase** - Reorders talks
  - Implementation: `ReorderTalksUseCaseImpl`
  - Result DTO: `ReorderTalksUseCase.Result`
  - Refactored View: `TalkListComponent`
- ✅ **AssignSpeakersToTalkUseCase** - Assigns speakers to talk
  - Implementation: `AssignSpeakersToTalkUseCaseImpl`
  - Result DTO: `AssignSpeakersToTalkUseCase.Result`
  - Note: Not directly integrated in views yet

### Admin Prize/Raffle Use Cases
- ✅ **DisplayPrizeListUseCase** - Shows prize list for an event
  - Implementation: `DisplayPrizeListUseCaseImpl`
  - DTO: `PrizeListAdminViewData`
  - Note: Not yet integrated in views
- ✅ **CreatePrizeUseCase** - Creates new prize
  - Implementation: `CreatePrizeUseCaseImpl`
  - Result DTO: `CreatePrizeUseCase.Result`
  - Note: Not yet integrated in views
- ✅ **UpdatePrizeUseCase** - Updates prize details
  - Implementation: `UpdatePrizeUseCaseImpl`
  - Result DTO: `UpdatePrizeUseCase.Result`
  - Note: Not yet integrated in views
- ✅ **DeletePrizeUseCase** - Deletes prize
  - Implementation: `DeletePrizeUseCaseImpl`
  - Result DTO: `DeletePrizeUseCase.Result`
  - Note: Not yet integrated in views
- ✅ **RunRaffleUseCase** - Awards prize to participant
  - Implementation: `RunRaffleUseCaseImpl`
  - Result DTO: `RunRaffleUseCase.Result`
  - Note: Not yet integrated in views
- ✅ **ManageRaffleParticipantsUseCase** - Manages participant raffle eligibility
  - Implementation: `ManageRaffleParticipantsUseCaseImpl`
  - Result DTO: `ManageRaffleParticipantsUseCase.Result`
  - Note: Not yet integrated in views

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