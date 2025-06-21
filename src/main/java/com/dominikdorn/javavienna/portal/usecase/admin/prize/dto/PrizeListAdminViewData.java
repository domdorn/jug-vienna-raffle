package com.dominikdorn.javavienna.portal.usecase.admin.prize.dto;

import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import java.time.LocalDate;
import java.util.List;

/**
 * DTO for displaying a list of prizes in the admin interface.
 */
public record PrizeListAdminViewData(
    Long eventId,
    String eventTitle,
    List<PrizeAdminItem> prizes,
    int totalPrizes,
    int availablePrizes,
    int wonPrizes
) {
    
    /**
     * Represents a single prize item in the admin list view.
     */
    public record PrizeAdminItem(
        Long id,
        String name,
        String description,
        String voucherCode,
        LocalDate validUntil,
        ParticipantRecord winner,
        Long eventId
    ) {
        /**
         * Check if the prize has been won
         */
        public boolean isWon() {
            return winner != null;
        }
        
        /**
         * Check if the prize has a voucher code
         */
        public boolean hasVoucher() {
            return voucherCode != null && !voucherCode.isBlank();
        }
        
        /**
         * Get a display-friendly winner name
         */
        public String getWinnerDisplayName() {
            if (winner == null) {
                return null;
            }
            return winner.member() != null ? winner.member().name() : "Unknown Winner";
        }
    }
}