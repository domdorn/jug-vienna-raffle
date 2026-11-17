package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.jdbi.v3.core.Jdbi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import com.dominikdorn.javavienna.portal.domain.model.MemberRecord;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import com.dominikdorn.javavienna.portal.domain.model.PrizeRecord;
import com.dominikdorn.javavienna.portal.domain.model.PrizeTemplateRecord;
import com.dominikdorn.javavienna.portal.port.out.PrizePort;

@Repository
public class PrizeJdbiAdapter implements PrizePort {

  private static final Logger log = LoggerFactory.getLogger(PrizeJdbiAdapter.class);
  private final Jdbi jdbi;
  private final Clock clock;

  public PrizeJdbiAdapter(Jdbi jdbi, Clock clock) {
    this.jdbi = jdbi;
    this.clock = clock;
  }

  @Override
  public Optional<PrizeRecord> getPrizeById(Long id) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT p.id, p.name, p.description, p.template_text,
                       p.event_id, p.voucher_code, p.valid_until
                FROM prize p
                WHERE p.id = :id
                """)
                .bind("id", id)
                .map(
                    (rs, ctx) ->
                        new PrizeRecord(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("description"),
                            rs.getString("template_text"),
                            null, // winner loaded separately if needed
                            rs.getLong("event_id"),
                            rs.getString("voucher_code"),
                            rs.getObject("valid_until", LocalDate.class)))
                .findOne());
  }

  @Override
  public List<PrizeRecord> getPrizesForEvent(Long eventId) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT p.id, p.name, p.description, p.template_text,
                       p.event_id, p.voucher_code, p.valid_until,
                       p.winner_participant_id, p.winner_name,
                       m.meetup_id AS winner_meetup_id
                FROM prize p
                LEFT JOIN participant part ON p.winner_participant_id = part.id
                LEFT JOIN member m ON part.member_id = m.id
                WHERE p.event_id = :eventId
                ORDER BY p.position, p.id
                """)
                .bind("eventId", eventId)
                .map(
                    (rs, ctx) -> {
                      Long winnerParticipantId = rs.getObject("winner_participant_id", Long.class);
                      String winnerName = rs.getString("winner_name");
                      String winnerMeetupId = rs.getString("winner_meetup_id");
                      // Create a ParticipantRecord if prize has a winner (by ID or name)
                      boolean hasWinner =
                          winnerParticipantId != null
                              || (winnerName != null && !winnerName.isBlank());
                      ParticipantRecord winner =
                          hasWinner
                              ? new ParticipantRecord(
                                  winnerParticipantId,
                                  MemberRecord.simple(null, winnerMeetupId, winnerName),
                                  null,
                                  null,
                                  false,
                                  false,
                                  null,
                                  null,
                                  null,
                                  null)
                              : null;
                      return new PrizeRecord(
                          rs.getLong("id"),
                          rs.getString("name"),
                          rs.getString("description"),
                          rs.getString("template_text"),
                          winner,
                          rs.getLong("event_id"),
                          rs.getString("voucher_code"),
                          rs.getObject("valid_until", LocalDate.class));
                    })
                .list());
  }

  @Override
  public List<PrizeTemplateRecord> getAllPrizeTemplateRecords() {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT id, name, description, template_text,
                       voucher_code, valid_until
                FROM prize_template
                ORDER BY name
                """)
                .map(
                    (rs, ctx) ->
                        new PrizeTemplateRecord(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("description"),
                            rs.getString("template_text"),
                            rs.getString("voucher_code"),
                            rs.getObject("valid_until", LocalDate.class)))
                .list());
  }

  @Override
  public List<PrizeTemplateRecord> getPrizeTemplateRecordsByName(String namePattern) {
    String searchPattern = "%" + namePattern.toLowerCase() + "%";
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT id, name, description, template_text,
                       voucher_code, valid_until
                FROM prize_template
                WHERE LOWER(name) LIKE :searchPattern
                ORDER BY name
                """)
                .bind("searchPattern", searchPattern)
                .map(
                    (rs, ctx) ->
                        new PrizeTemplateRecord(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("description"),
                            rs.getString("template_text"),
                            rs.getString("voucher_code"),
                            rs.getObject("valid_until", LocalDate.class)))
                .list());
  }

  @Override
  public Optional<PrizeTemplateRecord> getPrizeTemplateRecordById(Long id) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT id, name, description, template_text,
                       voucher_code, valid_until
                FROM prize_template
                WHERE id = :id
                """)
                .bind("id", id)
                .map(
                    (rs, ctx) ->
                        new PrizeTemplateRecord(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("description"),
                            rs.getString("template_text"),
                            rs.getString("voucher_code"),
                            rs.getObject("valid_until", LocalDate.class)))
                .findOne());
  }

  @Override
  public PrizeRecord createPrizeFromTemplateForEvent(
      Long templateId, Long eventId, String voucherCode) {
    log.info("Creating prize from template {} for event {}", templateId, eventId);

    return jdbi.withHandle(
        handle -> {
          // Get template
          PrizeTemplateRecord template =
              getPrizeTemplateRecordById(templateId)
                  .orElseThrow(
                      () ->
                          new IllegalArgumentException("Prize template not found: " + templateId));

          // Get the next position for this event
          Integer maxPosition =
              handle
                  .createQuery(
                      """
                SELECT COALESCE(MAX(position), 0)
                FROM prize
                WHERE event_id = :eventId
                """)
                  .bind("eventId", eventId)
                  .mapTo(Integer.class)
                  .one();

          Integer nextPosition = maxPosition + 1;

          // Create prize from template
          Long generatedId =
              handle
                  .createUpdate(
                      """
                INSERT INTO prize (
                    event_id, prize_template_id, name, description,
                    template_text, voucher_code, valid_until,
                    position, created_at, updated_at
                ) VALUES (
                    :eventId, :templateId, :name, :description,
                    :templateText, :voucherCode, :validUntil,
                    :position, :createdAt, :updatedAt
                )
                RETURNING id
                """)
                  .bind("eventId", eventId)
                  .bind("templateId", templateId)
                  .bind("name", template.name())
                  .bind("description", template.description())
                  .bind("templateText", template.templateText())
                  .bind("voucherCode", voucherCode != null ? voucherCode : template.voucherCode())
                  .bind("validUntil", template.validUntil())
                  .bind("position", nextPosition)
                  .bind("createdAt", LocalDateTime.now(clock))
                  .bind("updatedAt", LocalDateTime.now(clock))
                  .executeAndReturnGeneratedKeys("id")
                  .mapTo(Long.class)
                  .one();

          log.info("Successfully created prize with ID: {}", generatedId);

          return new PrizeRecord(
              generatedId,
              template.name(),
              template.description(),
              template.templateText(),
              null, // no winner yet
              eventId,
              voucherCode != null ? voucherCode : template.voucherCode(),
              template.validUntil());
        });
  }

  @Override
  public PrizeRecord savePrize(PrizeRecord prize) {
    log.info("Saving prize: {}", prize.name());

    if (prize.id() != null) {
      // Update existing prize
      return jdbi.withHandle(
          handle -> {
            // Get current winner info if winner is set
            Long winnerParticipantId = null;
            String winnerName = null;
            if (prize.winner() != null) {
              if (prize.winner().id() != null) {
                winnerParticipantId = prize.winner().id();
              }
              if (prize.winner().member() != null) {
                winnerName = prize.winner().member().name();
              }
            }

            handle
                .createUpdate(
                    """
                    UPDATE prize SET
                        name = :name,
                        description = :description,
                        template_text = :templateText,
                        voucher_code = :voucherCode,
                        valid_until = :validUntil,
                        winner_participant_id = :winnerParticipantId,
                        winner_name = :winnerName,
                        updated_at = :updatedAt
                    WHERE id = :id
                    """)
                .bind("id", prize.id())
                .bind("name", prize.name())
                .bind("description", prize.description())
                .bind("templateText", prize.templateText())
                .bind("voucherCode", prize.voucherCode())
                .bind("validUntil", prize.validUntil())
                .bind("winnerParticipantId", winnerParticipantId)
                .bind("winnerName", winnerName)
                .bind("updatedAt", LocalDateTime.now(clock))
                .execute();

            log.info("Successfully updated prize with ID: {}", prize.id());
            return getPrizeById(prize.id()).orElseThrow();
          });
    } else {
      // Insert new prize
      return jdbi.withHandle(
          handle -> {
            // Get the next position for this event
            Integer maxPosition =
                handle
                    .createQuery(
                        """
                    SELECT COALESCE(MAX(position), 0)
                    FROM prize
                    WHERE event_id = :eventId
                    """)
                    .bind("eventId", prize.eventId())
                    .mapTo(Integer.class)
                    .one();

            Integer nextPosition = maxPosition + 1;

            Long generatedId =
                handle
                    .createUpdate(
                        """
                    INSERT INTO prize (
                        event_id, name, description, template_text,
                        voucher_code, valid_until,
                        position, created_at, updated_at
                    ) VALUES (
                        :eventId, :name, :description, :templateText,
                        :voucherCode, :validUntil,
                        :position, :createdAt, :updatedAt
                    )
                    RETURNING id
                    """)
                    .bind("eventId", prize.eventId())
                    .bind("name", prize.name())
                    .bind("description", prize.description())
                    .bind("templateText", prize.templateText())
                    .bind("voucherCode", prize.voucherCode())
                    .bind("validUntil", prize.validUntil())
                    .bind("position", nextPosition)
                    .bind("createdAt", LocalDateTime.now(clock))
                    .bind("updatedAt", LocalDateTime.now(clock))
                    .executeAndReturnGeneratedKeys("id")
                    .mapTo(Long.class)
                    .one();

            log.info("Successfully created prize with ID: {}", generatedId);
            return getPrizeById(generatedId).orElseThrow();
          });
    }
  }

  @Override
  public PrizeTemplateRecord savePrizeTemplateRecord(PrizeTemplateRecord prizeTemplate) {
    log.info("Saving prize template: {}", prizeTemplate.name());

    if (prizeTemplate.id() != null) {
      // Update existing template
      return jdbi.withHandle(
          handle -> {
            handle
                .createUpdate(
                    """
                    UPDATE prize_template SET
                        name = :name,
                        description = :description,
                        template_text = :templateText,
                        voucher_code = :voucherCode,
                        valid_until = :validUntil,
                        updated_at = :updatedAt
                    WHERE id = :id
                    """)
                .bind("id", prizeTemplate.id())
                .bind("name", prizeTemplate.name())
                .bind("description", prizeTemplate.description())
                .bind("templateText", prizeTemplate.templateText())
                .bind("voucherCode", prizeTemplate.voucherCode())
                .bind("validUntil", prizeTemplate.validUntil())
                .bind("updatedAt", LocalDateTime.now(clock))
                .execute();

            log.info("Successfully updated prize template with ID: {}", prizeTemplate.id());
            return getPrizeTemplateRecordById(prizeTemplate.id()).orElseThrow();
          });
    } else {
      // Insert new template
      return jdbi.withHandle(
          handle -> {
            Long generatedId =
                handle
                    .createUpdate(
                        """
                    INSERT INTO prize_template (
                        name, description, template_text,
                        voucher_code, valid_until,
                        created_at, updated_at
                    ) VALUES (
                        :name, :description, :templateText,
                        :voucherCode, :validUntil,
                        :createdAt, :updatedAt
                    )
                    RETURNING id
                    """)
                    .bind("name", prizeTemplate.name())
                    .bind("description", prizeTemplate.description())
                    .bind("templateText", prizeTemplate.templateText())
                    .bind("voucherCode", prizeTemplate.voucherCode())
                    .bind("validUntil", prizeTemplate.validUntil())
                    .bind("createdAt", LocalDateTime.now(clock))
                    .bind("updatedAt", LocalDateTime.now(clock))
                    .executeAndReturnGeneratedKeys("id")
                    .mapTo(Long.class)
                    .one();

            log.info("Successfully created prize template with ID: {}", generatedId);
            return getPrizeTemplateRecordById(generatedId).orElseThrow();
          });
    }
  }

  @Override
  public PrizeRecord awardPrize(PrizeRecord prize, ParticipantRecord participant) {
    log.info("Awarding prize {} to participant {}", prize.id(), participant.id());

    return jdbi.withHandle(
        handle -> {
          // Get participant name from member table
          String participantName =
              handle
                  .createQuery(
                      """
                SELECT m.name
                FROM participant p
                JOIN member m ON p.member_id = m.id
                WHERE p.id = :participantId
                """)
                  .bind("participantId", participant.id())
                  .mapTo(String.class)
                  .one();

          handle
              .createUpdate(
                  """
                UPDATE prize SET
                    winner_participant_id = :participantId,
                    winner_name = :participantName,
                    won_by_participant_id = :participantId,
                    won_at = :wonAt,
                    updated_at = :updatedAt
                WHERE id = :prizeId
                """)
              .bind("prizeId", prize.id())
              .bind("participantId", participant.id())
              .bind("participantName", participantName)
              .bind("wonAt", LocalDateTime.now(clock))
              .bind("updatedAt", LocalDateTime.now(clock))
              .execute();

          log.info("Successfully awarded prize {} to participant {}", prize.id(), participant.id());
          return getPrizeById(prize.id()).orElseThrow();
        });
  }

  @Override
  public void deletePrize(Long prizeId) {
    log.info("Deleting prize with ID: {}", prizeId);

    jdbi.withHandle(
        handle -> {
          int rowsDeleted =
              handle.createUpdate("DELETE FROM prize WHERE id = :id").bind("id", prizeId).execute();

          if (rowsDeleted == 0) {
            throw new IllegalArgumentException("Prize not found: " + prizeId);
          }

          log.info("Successfully deleted prize with ID: {}", prizeId);
          return null;
        });
  }

  @Override
  public void deletePrizeTemplate(Long templateId) {
    log.info("Deleting prize template with ID: {}", templateId);

    jdbi.withHandle(
        handle -> {
          // Check if template is used by any prizes
          Long prizeCount =
              handle
                  .createQuery(
                      """
                SELECT COUNT(*)
                FROM prize
                WHERE prize_template_id = :templateId
                """)
                  .bind("templateId", templateId)
                  .mapTo(Long.class)
                  .one();

          if (prizeCount > 0) {
            throw new IllegalStateException(
                "Cannot delete prize template that is in use by " + prizeCount + " prizes");
          }

          int rowsDeleted =
              handle
                  .createUpdate("DELETE FROM prize_template WHERE id = :id")
                  .bind("id", templateId)
                  .execute();

          if (rowsDeleted == 0) {
            throw new IllegalArgumentException("Prize template not found: " + templateId);
          }

          log.info("Successfully deleted prize template with ID: {}", templateId);
          return null;
        });
  }
}
