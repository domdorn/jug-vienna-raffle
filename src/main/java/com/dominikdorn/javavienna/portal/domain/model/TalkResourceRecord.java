package com.dominikdorn.javavienna.portal.domain.model;

import java.time.LocalDateTime;

public record TalkResourceRecord(
    Long id,
    Long talkId,
    ResourceType resourceType,
    String url,
    String title,
    Integer orderIndex,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    
    public enum ResourceType {
        SLIDES,
        CODE,
        VIDEO
    }
    
    public static TalkResourceRecord createNew(
        Long talkId,
        ResourceType resourceType,
        String url,
        String title,
        Integer orderIndex
    ) {
        return new TalkResourceRecord(
            null,
            talkId,
            resourceType,
            url,
            title,
            orderIndex != null ? orderIndex : 0,
            LocalDateTime.now(),
            LocalDateTime.now()
        );
    }
    
    public TalkResourceRecord withId(Long id) {
        return new TalkResourceRecord(
            id, talkId, resourceType, url, title, orderIndex,
            createdAt, updatedAt
        );
    }
    
    public TalkResourceRecord withOrderIndex(Integer orderIndex) {
        return new TalkResourceRecord(
            id, talkId, resourceType, url, title, orderIndex,
            createdAt, LocalDateTime.now()
        );
    }
}