# JDBI Integration Tests Status

## Restored Tests ✅

### SpeakerListJdbiAdapterIntegrationTest
- **Status**: Fully restored and passing (6/6 tests)
- **Required fixes**:
  - Updated event INSERT statements to use current schema (`start_date_time`, `duration` instead of `date`, `start_time`, `end_time`)
  - Fixed JDBI API compatibility (`bind()` with cast instead of `bindNull()`)
  - Added proper image record creation for profile_image_uuid join to work correctly
- **Commit**: f7b3c9d

## Disabled Tests Requiring Significant Rework ❌

### EventListJdbiAdapterIntegrationTest.java.disabled
**Root cause**: Complete API incompatibility with current architecture

**Issues**:
1. Missing adapter: `EventWriteJdbiAdapter` (replaced by `EventDraftJdbiAdapter`)
2. `SpeakerRecord` constructor signature changed (different parameter order/count)
3. `EventRecord` no longer has `VenueType` and `EventStatus` enum fields
4. `EventListQueryPort` interface methods changed:
   - `findUpcomingEvents()` - doesn't exist
   - `findPastEvents()` - doesn't exist
   - `findAllEvents()` - doesn't exist
   - `findByDateRange()` - doesn't exist
5. `EventSummary` record no longer exists in port
6. `SponsorshipJdbiAdapter.createSponsorship()` signature changed

**Recommendation**: Complete rewrite required to align with current event sourcing architecture

### CompanyCardsJdbiAdapterIntegrationTest.java.disabled
**Root cause**: Domain model and port API changes

**Issues**:
1. Missing adapter: `EventWriteJdbiAdapter`
2. `SpeakerRecord` constructor incompatibility (15 parameters vs 12)
3. `EventRecord.VenueType` and `EventRecord.EventStatus` don't exist
4. `CompanyCardsQueryPort.CurrentSpeaker.speakerName()` changed to different accessor
5. `SponsorshipJdbiAdapter.createSponsorship()` signature changed

**Recommendation**: Requires updates to match current `CompanyCardsQueryPort` and domain models

### LocationJdbiAdapterIntegrationTest.java.disabled
**Root cause**: Missing adapter class

**Issues**:
1. Missing adapter: `EventWriteJdbiAdapter`

**Recommendation**: Replace with `EventDraftJdbiAdapter` and verify tests, likely additional API changes

### EventSourcingTestHelper.java.disabled
**Root cause**: Missing service class

**Issues**:
1. Missing class: `EventReplayService` in package `com.dominikdorn.javavienna.portal.application.service`
2. `EventRecord.VenueType` and `EventRecord.EventStatus` don't exist

**Recommendation**: Determine if event replay functionality exists elsewhere or needs to be reimplemented

## Common Issues Across Disabled Tests

1. **EventWriteJdbiAdapter missing**: All tests reference this adapter which no longer exists
   - Likely replaced by `EventDraftJdbiAdapter` as part of event sourcing refactoring

2. **EventRecord schema changes**: The domain model changed from having separate enum fields to a different structure
   - Old: `VenueType venueType`, `EventStatus status`
   - New: Different event representation (needs investigation)

3. **SpeakerRecord parameter changes**: Constructor signature incompatible
   - Expected: `(Long, String, String, String, UUID, String, String, String, String, boolean, LocalDateTime, LocalDateTime)`
   - Tests provide: Different parameter count/order

4. **Event sourcing architecture shift**: Tests written before event sourcing was fully implemented
   - Port interfaces changed significantly
   - Query methods removed or renamed
   - DTOs/records restructured

## Path Forward

### Option 1: Complete Rewrite (Recommended for remaining 4 tests)
- Study current architecture and port interfaces
- Rewrite tests from scratch using current APIs
- Use `SpeakerListJdbiAdapterIntegrationTest` as reference for patterns

### Option 2: Incremental Migration
- Start with simplest test (`LocationJdbiAdapterIntegrationTest`)
- Fix adapter references
- Update domain model usage
- Repeat for other tests

### Option 3: Defer
- Mark as technical debt
- Create new tests using current architecture
- Delete old `.disabled` files once coverage is equivalent

## Estimation

- **SpeakerListJdbiAdapterIntegrationTest**: ✅ Complete (2 hours)
- **LocationJdbiAdapterIntegrationTest**: ~1-2 hours (straightforward adapter swap)
- **EventSourcingTestHelper**: ~2-3 hours (depends on event replay availability)
- **CompanyCardsJdbiAdapterIntegrationTest**: ~4-6 hours (complex domain model changes)
- **EventListJdbiAdapterIntegrationTest**: ~6-8 hours (extensive port API changes)

**Total remaining**: ~13-19 hours of work
