# ApplicationService Refactoring List

This document lists all files in the `com.dominikdorn.javavienna.portal.adapter.in.views` package that use ApplicationService classes and need to be refactored to use use cases instead.

## Files Using ApplicationServices

### 1. `/views/companies/CompaniesView.java`
- **ApplicationServices Used:**
  - `CompanyApplicationService`
  - `SpeakerApplicationService`
  - `TalkApplicationService`
  - `SponsorshipApplicationService`
- **Methods to Replace:**
  - `companyService.getAllCompanies()`
  - `companyService.getCurrentSpeakersForCompany()`
  - `companyService.getAllSpeakersForCompany()`
  - `speakerService.getSpeakerById()`
  - `talkService.getTalksBySpeakerId()`
  - `sponsorshipService.isCompanyCurrentSponsor()`
  - `sponsorshipService.wasCompanyEverSponsor()`

### 2. `/views/companies/CompanyDetailDialog.java`
- **ApplicationServices Used:**
  - `CompanyApplicationService`
  - `SpeakerApplicationService`
  - `TalkApplicationService`
- **Methods to Replace:**
  - Various methods need to be identified

### 3. `/views/admin/EventDetailView.java`
- **ApplicationServices Used:**
  - `SpeakerApplicationService`
  - `CompanyApplicationService`
  - `PrizeApplicationService`
  - `ParticipantApplicationService`
  - `SpeakerBadgeApplicationService`
- **Methods to Replace:**
  - Various methods need to be identified

### 4. `/views/admin/GeneralRaffleView.java`
- **ApplicationServices Used:**
  - `PrizeApplicationService`
  - `ParticipantApplicationService`
  - `EventDraftApplicationService`
- **Methods to Replace:**
  - `prizeService.awardPrize()`
  - `prizeService.getPrizesForEvent()`
  - `participantService.markParticipantAttendedAndEnteredRaffle()`
  - `participantService.markParticipantNoShowAndEnteredRaffle()`
  - `participantService.getEventByMeetupId()`
  - `participantService.getParticipantsForEvent()`
  - `eventDraftService.getEventDraftById()`

### 5. `/views/admin/PrizeTemplatesView.java`
- **ApplicationServices Used:**
  - `PrizeApplicationService`
- **Methods to Replace:**
  - Various methods need to be identified

### 6. `/views/admin/SponsorshipsView.java`
- **ApplicationServices Used:**
  - `SponsorshipApplicationService`
  - `CompanyApplicationService`
- **Methods to Replace:**
  - Various methods need to be identified

### 7. `/views/admin/components/PrizeListComponent.java`
- **ApplicationServices Used:**
  - `PrizeApplicationService`
- **Methods to Replace:**
  - `prizeApplicationService.getAllPrizeTemplateRecords()`
  - `prizeApplicationService.createPrizeFromTemplateForEvent()`
  - `prizeApplicationService.savePrizeFormForEvent()`

### 8. `/views/admin/SpinWheelView.java`
- **ApplicationServices Used:**
  - `PrizeApplicationService`
  - `ParticipantApplicationService`
- **Methods to Replace:**
  - Various methods need to be identified

### 9. `/views/admin/TalkListComponent.java`
- **ApplicationServices Used:**
  - `SpeakerApplicationService`
  - `CompanyApplicationService`
  - `SpeakerBadgeApplicationService`
- **Methods to Replace:**
  - Various methods need to be identified

### 10. `/views/admin/SpeakerView.java`
- **ApplicationServices Used:**
  - `CompanyApplicationService`
  - `SpeakerBadgeApplicationService`
- **Methods to Replace:**
  - Various methods need to be identified

### 11. `/views/admin/EventsConsolidatedView.java`
- **ApplicationServices Used:**
  - `ParticipantApplicationService`
- **Methods to Replace:**
  - Various methods need to be identified

### 12. `/views/admin/SpeakerDialog.java`
- **ApplicationServices Used:**
  - `SpeakerApplicationService`
  - `CompanyApplicationService`
  - `SpeakerBadgeApplicationService`
- **Methods to Replace:**
  - Various methods need to be identified

### 13. `/views/admin/TalkDialog.java`
- **ApplicationServices Used:**
  - `SpeakerApplicationService`
  - `CompanyApplicationService`
  - `SpeakerBadgeApplicationService`
- **Methods to Replace:**
  - Various methods need to be identified

### 14. `/views/admin/SpeakerBadgeDialog.java`
- **ApplicationServices Used:**
  - `SpeakerBadgeApplicationService`
- **Methods to Replace:**
  - Various methods need to be identified

### 15. `/views/admin/SpeakerBadgesView.java`
- **ApplicationServices Used:**
  - `SpeakerBadgeApplicationService`
- **Methods to Replace:**
  - Various methods need to be identified

### 16. `/views/admin/SponsorshipDialog.java`
- **ApplicationServices Used:**
  - `CompanyApplicationService`
- **Methods to Replace:**
  - Various methods need to be identified

### 17. `/views/admin/components/ParticipantListComponent.java`
- **ApplicationServices Used:**
  - `ParticipantApplicationService`
- **Methods to Replace:**
  - `participantApplicationService.syncEventMembersByMeetupId()`
  - `participantApplicationService.getEventByMeetupId()`
  - `participantApplicationService.getParticipantsForEvent()`

### 18. `/views/masterdetail/MasterDetailView.java`
- **ApplicationServices Used:**
  - `MemberApplicationService`
- **Methods to Replace:**
  - `memberApplicationService.listMemberForms()`
  - `memberApplicationService.saveMemberForm()`
  - `memberApplicationService.getMemberFormById()`

### 19. `/views/admin/components/SyncMembersButton.java`
- **ApplicationServices Used:**
  - `ParticipantApplicationService`
- **Methods to Replace:**
  - Various methods need to be identified

### 20. `/views/admin/components/MeetupImportDialog.java`
- **ApplicationServices Used:**
  - `ParticipantApplicationService`
- **Methods to Replace:**
  - `meetupApplicationService.getEventByMeetupId()`
  - `meetupApplicationService.importEvent()`

## Summary

Total files to refactor: **20**

ApplicationServices used:
- `CompanyApplicationService` - 8 files
- `SpeakerApplicationService` - 5 files
- `TalkApplicationService` - 2 files
- `SponsorshipApplicationService` - 2 files
- `PrizeApplicationService` - 4 files
- `ParticipantApplicationService` - 7 files
- `EventDraftApplicationService` - 1 file
- `SpeakerBadgeApplicationService` - 6 files
- `MemberApplicationService` - 1 file

## Next Steps

1. Create use case classes for each ApplicationService method being used
2. Update each view to inject and use the new use case classes instead of ApplicationServices
3. Remove ApplicationService dependencies from the views
4. Update Spring configuration if needed