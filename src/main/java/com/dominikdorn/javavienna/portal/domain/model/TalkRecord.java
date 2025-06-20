package com.dominikdorn.javavienna.portal.domain.model;

import java.time.LocalDateTime;
import java.util.List;

public record TalkRecord(
    Long id,
    String title,
    String description,
    Integer durationMinutes,
    Integer orderIndex,
    List<Long> speakerIds,
    String slidesUrl,
    String sourceCodeUrl,
    String videoUrl,
    String talkLanguage,      // Language of the talk (e.g., "en", "de")
    String slidesLanguage,    // Language of the slides (e.g., "en", "de")
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    
    public static TalkRecord createNew(
        String title,
        String description,
        Integer durationMinutes,
        Integer orderIndex,
        List<Long> speakerIds
    ) {
        return new TalkRecord(
            null,
            title,
            description,
            durationMinutes,
            orderIndex,
            speakerIds,
            null, // slidesUrl
            null, // sourceCodeUrl
            null, // videoUrl
            "en", // Default to English
            "en", // Default to English
            LocalDateTime.now(),
            LocalDateTime.now()
        );
    }
    
    public TalkRecord withId(Long id) {
        return new TalkRecord(
            id, title, description, durationMinutes, orderIndex,
            speakerIds, slidesUrl, sourceCodeUrl, videoUrl, talkLanguage, slidesLanguage, createdAt, updatedAt
        );
    }
    
    public TalkRecord withUpdatedAt(LocalDateTime updatedAt) {
        return new TalkRecord(
            id, title, description, durationMinutes, orderIndex,
            speakerIds, slidesUrl, sourceCodeUrl, videoUrl, talkLanguage, slidesLanguage, createdAt, updatedAt
        );
    }
    
    public TalkRecord withOrderIndex(Integer orderIndex) {
        return new TalkRecord(
            id, title, description, durationMinutes, orderIndex,
            speakerIds, slidesUrl, sourceCodeUrl, videoUrl, talkLanguage, slidesLanguage, createdAt, LocalDateTime.now()
        );
    }
    
    public TalkRecord withResources(String slidesUrl, String sourceCodeUrl, String videoUrl) {
        return new TalkRecord(
            id, title, description, durationMinutes, orderIndex,
            speakerIds, slidesUrl, sourceCodeUrl, videoUrl, talkLanguage, slidesLanguage, createdAt, LocalDateTime.now()
        );
    }
    
    public TalkRecord withLanguages(String talkLanguage, String slidesLanguage) {
        return new TalkRecord(
            id, title, description, durationMinutes, orderIndex,
            speakerIds, slidesUrl, sourceCodeUrl, videoUrl, talkLanguage, slidesLanguage, createdAt, LocalDateTime.now()
        );
    }
}