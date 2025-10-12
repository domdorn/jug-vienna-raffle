package com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for displaying a list of sponsorships in the admin interface.
 */
public record SponsorshipListAdminViewData(
    List<SponsorshipAdminItem> sponsorships,
    int totalSponsorships,
    int activeSponsorships,
    int pastSponsorships,
    int futureSponsorships
) {
    
    /**
     * Represents a single sponsorship item in the admin list view.
     */
    public record SponsorshipAdminItem(
        Long id,
        Long companyId,
        String companyName,
        String companyWebsite,
        String companyLogoUrl,
        java.util.UUID companyLogoImageUuid,
        LocalDate fromDate,
        LocalDate toDate,
        String sponsorshipLevel,
        String notes,
        boolean isActive,
        boolean isPast,
        boolean isFuture,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
    ) {
        /**
         * Get the sponsorship status as a string
         */
        public String getStatus() {
            if (isActive) return "Active";
            if (isPast) return "Past";
            if (isFuture) return "Future";
            return "Unknown";
        }
        
        /**
         * Check if the sponsorship is ongoing (no end date)
         */
        public boolean isOngoing() {
            return toDate == null;
        }
        
        /**
         * Get formatted date range
         */
        public String getDateRange() {
            String from = fromDate != null ? fromDate.toString() : "";
            String to = toDate != null ? toDate.toString() : "Ongoing";
            return from + " - " + to;
        }
    }
}