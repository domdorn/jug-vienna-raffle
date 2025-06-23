package com.dominikdorn.javavienna.portal.usecase.admin.company.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Data transfer object containing company data for the admin list view.
 */
public record CompanyListAdminViewData(
    List<CompanyAdminItem> companies,
    int totalCount
) {
    
    /**
     * Represents a company in the admin list with aggregated data.
     */
    public record CompanyAdminItem(
        Long id,
        String name,
        String description,
        String logoUrl,
        java.util.UUID logoImageUuid,
        String websiteUrl,
        int currentSpeakerCount,
        int totalSpeakerCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
    ) {
        /**
         * Check if company has a logo.
         */
        public boolean hasLogo() {
            return logoUrl != null && !logoUrl.isEmpty();
        }
        
        /**
         * Check if company has a website.
         */
        public boolean hasWebsite() {
            return websiteUrl != null && !websiteUrl.isEmpty();
        }
    }
}