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
            LocalDateTime.now(),
            LocalDateTime.now()
        );
    }
    
    public TalkRecord withId(Long id) {
        return new TalkRecord(
            id, title, description, durationMinutes, orderIndex,
            speakerIds, createdAt, updatedAt
        );
    }
    
    public TalkRecord withUpdatedAt(LocalDateTime updatedAt) {
        return new TalkRecord(
            id, title, description, durationMinutes, orderIndex,
            speakerIds, createdAt, updatedAt
        );
    }
    
    public TalkRecord withOrderIndex(Integer orderIndex) {
        return new TalkRecord(
            id, title, description, durationMinutes, orderIndex,
            speakerIds, createdAt, LocalDateTime.now()
        );
    }
}