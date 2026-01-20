package com.dominikdorn.javavienna.portal.usecase.admin.prize.dto;

import java.time.LocalDate;
import java.util.List;

import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;

/** DTO for displaying a list of prizes in the admin interface. */
public record PrizeListAdminViewData(
    Long eventId,
    String eventTitle,
    List<PrizeAdminItem> prizes,
    int totalPrizes,
    int availablePrizes,
    int wonPrizes) {

  /** Represents a single prize item in the admin list view. */
  public record PrizeAdminItem(
      Long id,
      String name,
      String description,
      String voucherCode,
      LocalDate validUntil,
      ParticipantRecord winner,
      Long eventId) {
    /** Check if the prize has been won */
    public boolean isWon() {
      return winner != null;
    }

    /** Check if the prize has a voucher code */
    public boolean hasVoucher() {
      return voucherCode != null && !voucherCode.isBlank();
    }

    /** Get a display-friendly winner name */
    public String getWinnerDisplayName() {
      if (winner == null) {
        return null;
      }
      return winner.member() != null ? winner.member().name() : "Unknown Winner";
    }

    /** Get the Meetup profile URL for the winner */
    public String getWinnerMeetupProfileUrl() {
      if (winner == null || winner.member() == null || winner.member().meetupId() == null) {
        return null;
      }
      return "https://www.meetup.com/members/" + winner.member().meetupId() + "/";
    }
  }
}
