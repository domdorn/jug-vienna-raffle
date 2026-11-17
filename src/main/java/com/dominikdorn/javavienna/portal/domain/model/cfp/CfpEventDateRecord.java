package com.dominikdorn.javavienna.portal.domain.model.cfp;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;

public record CfpEventDateRecord(
    Long id,
    LocalDate potentialDate,
    LocalTime startTime,
    LocalTime endTime,
    String venueName,
    String notes,
    boolean isActive,
    boolean isConfirmed,
    Long confirmedEventId,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {

  public static CfpEventDateRecord createNew(
      LocalDate potentialDate,
      LocalTime startTime,
      LocalTime endTime,
      String venueName,
      String notes,
      Clock clock) {
    return new CfpEventDateRecord(
        null,
        potentialDate,
        startTime,
        endTime,
        venueName,
        notes,
        true,
        false,
        null,
        OffsetDateTime.now(clock),
        OffsetDateTime.now(clock));
  }

  public CfpEventDateRecord withConfirmedEvent(Long eventId, Clock clock) {
    return new CfpEventDateRecord(
        id,
        potentialDate,
        startTime,
        endTime,
        venueName,
        notes,
        isActive,
        true,
        eventId,
        createdAt,
        OffsetDateTime.now(clock));
  }

  public CfpEventDateRecord deactivate(Clock clock) {
    return new CfpEventDateRecord(
        id,
        potentialDate,
        startTime,
        endTime,
        venueName,
        notes,
        false,
        isConfirmed,
        confirmedEventId,
        createdAt,
        OffsetDateTime.now(clock));
  }
}
