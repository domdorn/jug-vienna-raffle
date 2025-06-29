package com.dominikdorn.javavienna.portal.domain.model.cfp;

import java.time.OffsetDateTime;

public record CfpProposalRecord(
    Long id,
    Long cfpSpeakerProfileId,
    String title,
    String abstractText,
    String description,
    Integer durationMinutes,
    TalkType talkType,
    DifficultyLevel difficultyLevel,
    String tags,
    String targetAudience,
    String prerequisites,
    String speakerNotes,
    String slidesUrl,
    String repoUrl,
    ProposalStatus status,
    String reviewNotes,
    String reviewedBy,
    OffsetDateTime reviewedAt,
    Integer notificationDaysBefore,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {
    
    public enum TalkType {
        PRESENTATION("Presentation"),
        WORKSHOP("Workshop"),
        LIGHTNING_TALK("Lightning Talk"),
        PANEL("Panel Discussion"),
        KEYNOTE("Keynote");
        
        private final String displayName;
        
        TalkType(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    public enum DifficultyLevel {
        BEGINNER("Beginner"),
        INTERMEDIATE("Intermediate"),
        ADVANCED("Advanced"),
        EXPERT("Expert");
        
        private final String displayName;
        
        DifficultyLevel(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    public enum ProposalStatus {
        SUBMITTED("Submitted"),
        UNDER_REVIEW("Under Review"),
        ACCEPTED("Accepted"),
        REJECTED("Rejected"),
        WITHDRAWN("Withdrawn");
        
        private final String displayName;
        
        ProposalStatus(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    public static CfpProposalRecord createNew(
        Long cfpSpeakerProfileId,
        String title,
        String abstractText,
        String description,
        Integer durationMinutes,
        TalkType talkType,
        DifficultyLevel difficultyLevel,
        String tags,
        String targetAudience,
        String prerequisites,
        String speakerNotes,
        String slidesUrl,
        String repoUrl,
        Integer notificationDaysBefore
    ) {
        return new CfpProposalRecord(
            null,
            cfpSpeakerProfileId,
            title,
            abstractText,
            description,
            durationMinutes != null ? durationMinutes : 45,
            talkType,
            difficultyLevel,
            tags,
            targetAudience,
            prerequisites,
            speakerNotes,
            slidesUrl,
            repoUrl,
            ProposalStatus.SUBMITTED,
            null,
            null,
            null,
            notificationDaysBefore != null ? notificationDaysBefore : 14,
            OffsetDateTime.now(),
            OffsetDateTime.now()
        );
    }
    
    public CfpProposalRecord withReview(ProposalStatus newStatus, String reviewNotes, String reviewedBy) {
        return new CfpProposalRecord(
            id, cfpSpeakerProfileId, title, abstractText, description, durationMinutes,
            talkType, difficultyLevel, tags, targetAudience, prerequisites, speakerNotes,
            slidesUrl, repoUrl, newStatus, reviewNotes, reviewedBy, OffsetDateTime.now(),
            notificationDaysBefore, createdAt, OffsetDateTime.now()
        );
    }
    
    public CfpProposalRecord withdraw() {
        return withReview(ProposalStatus.WITHDRAWN, "Withdrawn by speaker", null);
    }
}