package com.dominikdorn.javavienna.portal.usecase.admin.speaker.dto;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerBadgeRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Data transfer object containing speaker data for the admin list view.
 */
public record SpeakerListAdminViewData(
    List<SpeakerAdminItem> speakers,
    int totalCount
) {
    
    /**
     * Represents a speaker in the admin list.
     */
    public record SpeakerAdminItem(
        Long id,
        String name,
        String bio,
        String profilePicUrl,
        java.util.UUID profileImageUuid,
        String linkedinUrl,
        String twitterHandle,
        String githubHandle,
        String websiteUrl,
        boolean active,
        List<SpeakerCompanyRecord> companies,
        List<SpeakerBadgeRecord> badges,
        int talkCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
    ) {
        /**
         * Check if speaker has any social links.
         */
        public boolean hasSocialLinks() {
            return (linkedinUrl != null && !linkedinUrl.isEmpty()) ||
                   (twitterHandle != null && !twitterHandle.isEmpty()) ||
                   (githubHandle != null && !githubHandle.isEmpty()) ||
                   (websiteUrl != null && !websiteUrl.isEmpty());
        }
        
        /**
         * Get the current company name if any.
         * Note: This requires the company names to be loaded separately.
         */
        public String getCurrentCompanyName() {
            // For now, return null as we only have company IDs
            // The view should handle loading company names if needed
            return null;
        }
    }
}