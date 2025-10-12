package com.dominikdorn.javavienna.portal.usecase.speaker.dto;

import java.util.List;

/**
 * Data transfer object containing all speaker data for the speakers list view.
 */
public record SpeakerListViewData(
    List<SpeakerCard> speakers,
    int totalCount
) {
    
    /**
     * Represents a speaker card in the grid.
     */
    public record SpeakerCard(
        Long id,
        String name,
        String profilePicUrl,
        java.util.UUID profileImageUuid,
        String bio,
        String companyName,
        String jobTitle,
        String twitterHandle,
        String githubHandle,
        String websiteUrl,
        String linkedinUrl,
        boolean hasProfilePic,
        boolean hasSocialLinks,
        int talkCount
    ) {
        /**
         * Get display text for company/job title.
         */
        public String getCompanyDisplay() {
            if (jobTitle != null && companyName != null) {
                return jobTitle + " at " + companyName;
            } else if (companyName != null) {
                return companyName;
            } else if (jobTitle != null) {
                return jobTitle;
            }
            return null;
        }
        
        /**
         * Get full Twitter URL.
         */
        public String getTwitterUrl() {
            if (twitterHandle == null || twitterHandle.isEmpty()) {
                return null;
            }
            if (twitterHandle.startsWith("http")) {
                return twitterHandle;
            }
            return "https://twitter.com/" + twitterHandle.replace("@", "");
        }
        
        /**
         * Get full GitHub URL.
         */
        public String getGithubUrl() {
            if (githubHandle == null || githubHandle.isEmpty()) {
                return null;
            }
            if (githubHandle.startsWith("http")) {
                return githubHandle;
            }
            return "https://github.com/" + githubHandle;
        }
    }
}