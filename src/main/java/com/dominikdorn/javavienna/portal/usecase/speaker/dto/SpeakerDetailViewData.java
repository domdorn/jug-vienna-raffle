package com.dominikdorn.javavienna.portal.usecase.speaker.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * Data transfer object containing all data needed to display the speaker detail view.
 */
public record SpeakerDetailViewData(
    Long id,
    String name,
    String bio,
    String profilePicUrl,
    java.util.UUID profileImageUuid,
    String currentCompanyName,
    String currentJobTitle,
    String linkedinUrl,
    String twitterHandle,
    String githubHandle,
    String websiteUrl,
    List<TalkHistory> talks,
    List<CareerHistory> careerHistory,
    boolean hasProfilePic,
    boolean hasSocialLinks
) {
    
    /**
     * Represents a talk given by the speaker.
     */
    public record TalkHistory(
        Long talkId,
        String title,
        Integer durationMinutes,
        Long eventId,
        String eventTitle,
        OffsetDateTime eventStartDateTime,
        ZonedDateTime eventViennaTime,
        String companyNameAtEvent,
        String jobTitleAtEvent
    ) {}
    
    /**
     * Represents career history at a company.
     */
    public record CareerHistory(
        Long companyId,
        String companyName,
        String jobTitle,
        LocalDate startDate,
        LocalDate endDate,
        boolean isCurrent,
        String periodDisplay
    ) {
        public String getPeriodDisplay() {
            if (periodDisplay != null) {
                return periodDisplay;
            }
            
            if (startDate == null) {
                return "";
            }
            
            String start = startDate.format(java.time.format.DateTimeFormatter.ofPattern("MMM yyyy"));
            if (endDate != null) {
                return start + " - " + endDate.format(java.time.format.DateTimeFormatter.ofPattern("MMM yyyy"));
            } else if (isCurrent) {
                return start + " - Present";
            }
            return start;
        }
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
        String handle = twitterHandle.startsWith("@") ? twitterHandle.substring(1) : twitterHandle;
        return "https://twitter.com/" + handle;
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
    
    /**
     * Get display text for current company/job title.
     */
    public String getCurrentCompanyDisplay() {
        if (currentJobTitle != null && currentCompanyName != null) {
            return currentJobTitle + " at " + currentCompanyName;
        } else if (currentCompanyName != null) {
            return currentCompanyName;
        } else if (currentJobTitle != null) {
            return currentJobTitle;
        }
        return null;
    }
}