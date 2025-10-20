package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.PrizeRecord;
import com.dominikdorn.javavienna.portal.domain.model.PrizeTemplateRecord;

class PrizeJdbiAdapterIntegrationTest extends BaseJdbiIntegrationTest {

  @Autowired private PrizeJdbiAdapter prizeAdapter;

  @Autowired private EventDraftJdbiAdapter eventAdapter;

  private Long eventId;

  @BeforeEach
  void setUp() {
    clearDatabase();

    // Create test event using EventDraftRecord
    EventDraftRecord eventDraft =
        eventAdapter.saveEventDraft(
            new EventDraftRecord(
                null, // id
                "Test Event", // title
                "Event for prizes", // description
                OffsetDateTime.now().plusDays(7), // startDateTime
                "3h", // duration
                null, // venueId
                null, // howToFindUs
                null, // latitude
                null, // longitude
                EventDraftRecord.EventDraftStatus.PUBLISHED, // status
                "PUBLISHED", // publishStatus
                null, // question
                true, // selfRsvp
                null, // featuredPhotoId
                List.of(), // eventHosts
                List.of(), // topics
                List.of(), // attributes
                null, // speakerName
                null, // speakerBio
                null, // speakerCompany
                false, // isPaidEvent
                null, // feeAmount
                "EUR", // feeCurrency
                null, // feeDescription
                null, // rsvpOpenTime
                null, // rsvpCloseTime
                null, // guestLimit
                false, // allowGuests
                OffsetDateTime.now(), // createdAt
                OffsetDateTime.now(), // updatedAt
                null, // meetupEventId
                "https://meetup.com/test", // meetupEventUrl
                null, // meetupId
                null, // syncStatus
                null, // lastSyncedAt
                null, // token
                false, // prizesEnabled
                null, // raffleExecutedAt
                List.of(), // prizes
                List.of(), // talks
                List.of() // participants
                ));
    eventId = eventDraft.id();
  }

  @Test
  void savePrize_shouldCreateNewPrize() {
    // Given
    PrizeRecord prize =
        new PrizeRecord(
            null,
            "IntelliJ IDEA License",
            "One year license for IntelliJ IDEA Ultimate",
            "Congratulations {{WINNER_NAME}}! You won {{PRIZE_NAME}}!",
            null, // winner
            eventId,
            "IDEA-2024-001",
            LocalDate.now().plusYears(1));

    // When
    PrizeRecord savedPrize = prizeAdapter.savePrize(prize);

    // Then
    assertThat(savedPrize.id()).isNotNull();
    assertThat(savedPrize.name()).isEqualTo("IntelliJ IDEA License");
    assertThat(savedPrize.description()).isEqualTo("One year license for IntelliJ IDEA Ultimate");
    assertThat(savedPrize.templateText())
        .isEqualTo("Congratulations {{WINNER_NAME}}! You won {{PRIZE_NAME}}!");
    assertThat(savedPrize.voucherCode()).isEqualTo("IDEA-2024-001");
    assertThat(savedPrize.validUntil()).isEqualTo(LocalDate.now().plusYears(1));
  }

  @Test
  void updatePrize_shouldUpdateExistingPrize() {
    // Given
    PrizeRecord prize =
        prizeAdapter.savePrize(
            new PrizeRecord(
                null,
                "Original Prize",
                "Original description",
                "Original template",
                null,
                eventId,
                null,
                null));

    // When
    PrizeRecord updatedPrize =
        new PrizeRecord(
            prize.id(),
            "Updated Prize",
            "Updated description",
            "Updated template {{WINNER_NAME}}",
            null,
            eventId,
            "VOUCHER-123",
            LocalDate.now().plusMonths(6));
    PrizeRecord result = prizeAdapter.savePrize(updatedPrize);

    // Then
    assertThat(result.id()).isEqualTo(prize.id());
    assertThat(result.name()).isEqualTo("Updated Prize");
    assertThat(result.description()).isEqualTo("Updated description");
    assertThat(result.templateText()).isEqualTo("Updated template {{WINNER_NAME}}");
    assertThat(result.voucherCode()).isEqualTo("VOUCHER-123");
    assertThat(result.validUntil()).isEqualTo(LocalDate.now().plusMonths(6));
  }

  @Test
  void deletePrize_shouldDeletePrize() {
    // Given
    PrizeRecord prize =
        prizeAdapter.savePrize(
            new PrizeRecord(null, "To Delete", "Will be deleted", null, null, eventId, null, null));

    // When
    prizeAdapter.deletePrize(prize.id());

    // Then
    Optional<PrizeRecord> found = prizeAdapter.getPrizeById(prize.id());
    assertThat(found).isEmpty();
  }

  @Test
  void getPrizeById_shouldReturnPrize() {
    // Given
    PrizeRecord prize =
        prizeAdapter.savePrize(
            new PrizeRecord(
                null,
                "Find Me",
                "Prize to find",
                "Template text",
                null,
                eventId,
                "FIND-ME-123",
                LocalDate.now().plusDays(90)));

    // When
    Optional<PrizeRecord> found = prizeAdapter.getPrizeById(prize.id());

    // Then
    assertThat(found).isPresent();
    assertThat(found.get().name()).isEqualTo("Find Me");
    assertThat(found.get().eventId()).isEqualTo(eventId);
    assertThat(found.get().voucherCode()).isEqualTo("FIND-ME-123");
  }

  @Test
  void getPrizesForEvent_shouldReturnAllPrizesForEvent() {
    // Given
    EventDraftRecord event2 =
        eventAdapter.saveEventDraft(
            new EventDraftRecord(
                null,
                "Event 2",
                "Another event",
                OffsetDateTime.now().plusDays(14),
                "3h",
                null,
                null,
                null,
                null,
                EventDraftRecord.EventDraftStatus.DRAFT,
                "DRAFT",
                null,
                true,
                null,
                List.of(),
                List.of(),
                List.of(),
                null,
                null,
                null,
                false,
                null,
                "EUR",
                null,
                null,
                null,
                null,
                false,
                OffsetDateTime.now(),
                OffsetDateTime.now(),
                null,
                "https://meetup.com/test2",
                null,
                null,
                null,
                null,
                false,
                null,
                List.of(),
                List.of(),
                List.of()));

    // Create prizes for event1
    prizeAdapter.savePrize(
        new PrizeRecord(null, "Prize 1", "First prize", null, null, eventId, null, null));
    prizeAdapter.savePrize(
        new PrizeRecord(null, "Prize 2", "Second prize", null, null, eventId, null, null));
    prizeAdapter.savePrize(
        new PrizeRecord(null, "Prize 3", "Third prize", null, null, eventId, null, null));

    // Create prize for event2
    prizeAdapter.savePrize(
        new PrizeRecord(
            null, "Other Prize", "For other event", null, null, event2.id(), null, null));

    // When
    List<PrizeRecord> prizes = prizeAdapter.getPrizesForEvent(eventId);

    // Then
    assertThat(prizes).hasSize(3);
    assertThat(prizes)
        .extracting(PrizeRecord::name)
        .containsExactlyInAnyOrder("Prize 1", "Prize 2", "Prize 3");
  }

  @Test
  void savePrizeTemplate_shouldCreateNewTemplate() {
    // Given
    PrizeTemplateRecord template =
        new PrizeTemplateRecord(
            null,
            "JetBrains License Template",
            "One year license for JetBrains products",
            "Congratulations {{WINNER_NAME}}! You've won {{PRIZE_NAME}}. Valid until {{VALID_UNTIL}}. Code: {{VOUCHER_CODE}}",
            "JB-TEMPLATE",
            LocalDate.now().plusYears(1));

    // When
    PrizeTemplateRecord saved = prizeAdapter.savePrizeTemplateRecord(template);

    // Then
    assertThat(saved.id()).isNotNull();
    assertThat(saved.name()).isEqualTo("JetBrains License Template");
    assertThat(saved.templateText())
        .contains("{{WINNER_NAME}}", "{{PRIZE_NAME}}", "{{VALID_UNTIL}}", "{{VOUCHER_CODE}}");
  }

  @Test
  void getAllPrizeTemplateRecords_shouldReturnAllTemplates() {
    // Given
    prizeAdapter.savePrizeTemplateRecord(
        new PrizeTemplateRecord(null, "Template A", "Description A", "Text A", null, null));
    prizeAdapter.savePrizeTemplateRecord(
        new PrizeTemplateRecord(null, "Template B", "Description B", "Text B", null, null));

    // When
    List<PrizeTemplateRecord> templates = prizeAdapter.getAllPrizeTemplateRecords();

    // Then
    assertThat(templates).hasSizeGreaterThanOrEqualTo(2);
    assertThat(templates)
        .extracting(PrizeTemplateRecord::name)
        .contains("Template A", "Template B");
  }

  @Test
  void getPrizeTemplateRecordsByName_shouldFindMatchingTemplates() {
    // Given
    prizeAdapter.savePrizeTemplateRecord(
        new PrizeTemplateRecord(
            null, "JetBrains License", "JetBrains description", "JetBrains template", null, null));
    prizeAdapter.savePrizeTemplateRecord(
        new PrizeTemplateRecord(
            null, "AWS Credits", "AWS description", "AWS template", null, null));
    prizeAdapter.savePrizeTemplateRecord(
        new PrizeTemplateRecord(
            null,
            "Another JetBrains Product",
            "Another JetBrains desc",
            "Another template",
            null,
            null));

    // When
    List<PrizeTemplateRecord> jetbrainsTemplates =
        prizeAdapter.getPrizeTemplateRecordsByName("JetBrains");

    // Then
    assertThat(jetbrainsTemplates).hasSizeGreaterThanOrEqualTo(2);
    assertThat(jetbrainsTemplates)
        .extracting(PrizeTemplateRecord::name)
        .contains("JetBrains License", "Another JetBrains Product");
  }

  @Test
  void deletePrizesForEvent_shouldDeleteAllPrizesForEvent() {
    // Given
    EventDraftRecord event2 =
        eventAdapter.saveEventDraft(
            new EventDraftRecord(
                null,
                "Event 2",
                "Another event",
                OffsetDateTime.now().plusDays(14),
                "3h",
                null,
                null,
                null,
                null,
                EventDraftRecord.EventDraftStatus.DRAFT,
                "DRAFT",
                null,
                true,
                null,
                List.of(),
                List.of(),
                List.of(),
                null,
                null,
                null,
                false,
                null,
                "EUR",
                null,
                null,
                null,
                null,
                false,
                OffsetDateTime.now(),
                OffsetDateTime.now(),
                null,
                "https://meetup.com/test2",
                null,
                null,
                null,
                null,
                false,
                null,
                List.of(),
                List.of(),
                List.of()));

    // Create prizes for both events
    prizeAdapter.savePrize(
        new PrizeRecord(null, "Event1 Prize1", "Prize", null, null, eventId, null, null));
    prizeAdapter.savePrize(
        new PrizeRecord(null, "Event1 Prize2", "Prize", null, null, eventId, null, null));
    prizeAdapter.savePrize(
        new PrizeRecord(null, "Event2 Prize", "Prize", null, null, event2.id(), null, null));

    // When
    // Delete each prize individually
    List<PrizeRecord> prizesToDelete = prizeAdapter.getPrizesForEvent(eventId);
    prizesToDelete.forEach(prize -> prizeAdapter.deletePrize(prize.id()));

    // Then
    List<PrizeRecord> event1Prizes = prizeAdapter.getPrizesForEvent(eventId);
    List<PrizeRecord> event2Prizes = prizeAdapter.getPrizesForEvent(event2.id());

    assertThat(event1Prizes).isEmpty();
    assertThat(event2Prizes).hasSize(1);
    assertThat(event2Prizes.get(0).name()).isEqualTo("Event2 Prize");
  }
}
