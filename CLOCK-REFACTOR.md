# Inject Clock everywhere — work queue & primer

Goal: remove every bare `now()` / `System.currentTimeMillis()` from `src/main`. All time reads go
through a single injected `java.time.Clock` so time is controllable in tests. Scope: ALL layers
(use-cases, adapters, application services, domain-record factories, Vaadin views, REST controllers).

## Foundation (DONE)
- `Clock` bean added in `application/config/ServiceConfig.java` → `Clock.systemDefaultZone()`
  (preserves the exact behavior of the previous bare `LocalDateTime.now()` / `OffsetDateTime.now()`).

## Conversion rules
- **Injectable Spring beans** (`@Service`/`@Component`/`@Repository`/`@Controller`/`@RestController`
  /`@Route` Vaadin views): add a `private final Clock clock;` field and a `Clock clock` constructor
  parameter (append to the existing explicit constructor — these were just de-Lombok'd, so the
  constructor exists). Then:
  - `LocalDateTime.now()` → `LocalDateTime.now(clock)`
  - `OffsetDateTime.now()` → `OffsetDateTime.now(clock)`
  - `LocalDate.now()` → `LocalDate.now(clock)`
  - `Instant.now()` → `Instant.now(clock)`
  - `System.currentTimeMillis()` → `clock.millis()`
  - Vaadin views are Spring beans here (constructor-injected) — add the `Clock` param to their ctor.
- **Domain records** (`domain/model/*Record.java`): records can't hold an injected Clock. Every
  `static` factory and every instance "wither" that calls `now()` gets a `Clock clock` parameter
  as the **LAST** parameter; internal calls become `now(clock)`. See the SIGNATURE TABLE below
  (filled in once records are converted).
- **Callers of a record factory/wither** (that gained a `Clock` param): append the caller's
  available `clock` as the **last argument**. In a bean, that's the injected `clock`. In records
  calling other records, thread the `clock` param through.
- **Tests**: use a clock. Preferred: a field `private final Clock clock = Clock.systemDefaultZone();`
  (or `Clock.fixed(Instant.parse("2025-06-01T00:00:00Z"), ZoneOffset.UTC)` where a deterministic
  time is asserted). Pass it as the last arg to any factory/wither call that now requires one, and
  use `now(clock)` where a test builds its own timestamps that must match.

## Safe order
1. Foundation Clock bean (DONE).
2. Convert ALL 15 records (append `Clock` param to now()-using factories/withers). Produces the
   SIGNATURE TABLE. Build stays broken until callers are fixed — that is expected.
3. Convert all injectable beans (inject Clock, fix own now() calls, pass clock to record calls).
4. Fix all tests (pass a clock to factory/wither calls; use fixed clock where asserting time).
5. `mvn -o clean compile test-compile`, then `mvn -o clean verify`. Fix the time-bomb test
   `MeetupEventWithRsvpWrapperTest` (assert the fixture's exact date instead of isAfter(now())).

## SIGNATURE TABLE (record methods that gained a trailing `Clock clock` param)
Every call to one of these methods must append the caller's `clock` as the LAST argument.

- **LocationRecord**: `createNew(...)`, `withUpdatedDetails(...)`
- **SpeakerRecord**: `createNew(name, bio, profilePicUrl)`, `deactivate()`
- **MemberFormRecord**: `empty()`
- **NameGameScoreRecord**: `createNew(userId, userName)`, `updateWithGameResult(pointsEarned, perfectGame, gameStreak)`
- **EventDraftRecord**: `empty()`, `withExported(meetupId, meetupEventUrl)`
- **NameGameSessionRecord**: `createNew(userId, eventId)`, `complete()`
- **SpeakerCompanyRecord**: `createNew(speakerId, companyId, startDate, endDate, jobTitle, current)`
- **DomainEventRecord**: `speakerCreated(...)`, `speakerUpdated(...)`, `talkCreated(...)`, `eventPublished(...)`, `companyCreated(...)`
- **TalkResourceRecord**: `createNew(talkId, resourceType, url, title, orderIndex)`, `withOrderIndex(orderIndex)`
- **CompanyRecord**: `createNew(name, logoUrl, websiteUrl, description)`, `update(name, logoUrl, websiteUrl, description)`
- **TalkRecord**: `createNew(...)`, `withOrderIndex(orderIndex)`, `withResources(resources)`, `withLanguages(talkLanguage, slidesLanguage)`
- **SponsorshipRecord**: `createNew(...)`, `isActive()`, `isPast()`
- **CfpEventDateRecord**: `createNew(...)`, `withConfirmedEvent(eventId)`, `deactivate()`
- **CfpProposalRecord**: `createNew(...)`, `withReview(newStatus, reviewNotes, reviewedBy)`, `withdraw()`
- **CfpProposalAvailabilityRecord**: `createNew(cfpProposalId, cfpEventDateId, isAvailable, availabilityNotes)`

NOTE: `SponsorshipRecord.isActive`/`isPast` and these withers are called from UI views and
use-cases too — every such call site appends `clock`.

## Acceptance
- `grep -rnE "(Instant|LocalDate|LocalDateTime|OffsetDateTime|ZonedDateTime)\.now\(\)|System\.currentTimeMillis\(\)" src/main` → 0
- `mvn -o clean verify` → BUILD SUCCESS.
- Cohesive commits; do not fold in the in-flight pom/frontend edits.
