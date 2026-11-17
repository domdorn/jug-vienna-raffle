package com.dominikdorn.javavienna.portal.domain.model;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record SponsorshipRecord(
    Long id,
    Long companyId,
    LocalDate fromDate,
    LocalDate toDate,
    String sponsorshipLevel,
    String notes,
    LocalDateTime createdAt,
    LocalDateTime updatedAt) {
  public static SponsorshipRecord createNew(
      Long companyId,
      LocalDate fromDate,
      LocalDate toDate,
      String sponsorshipLevel,
      String notes,
      Clock clock) {
    return new SponsorshipRecord(
        null,
        companyId,
        fromDate,
        toDate,
        sponsorshipLevel,
        notes,
        LocalDateTime.now(clock),
        LocalDateTime.now(clock));
  }

  public boolean isActive(Clock clock) {
    LocalDate now = LocalDate.now(clock);
    return (fromDate == null || !fromDate.isAfter(now))
        && (toDate == null || !toDate.isBefore(now));
  }

  public boolean isPast(Clock clock) {
    return toDate != null && toDate.isBefore(LocalDate.now(clock));
  }
}
