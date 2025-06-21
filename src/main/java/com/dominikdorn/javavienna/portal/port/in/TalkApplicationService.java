package com.dominikdorn.javavienna.portal.port.in;

import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;

import java.util.List;
import java.util.Optional;

/**
 * Application service for managing talks.
 * This service handles all operations related to talks in the admin interface.
 */
public interface TalkApplicationService {
    
    /**
     * Get all talks
     */
    List<TalkRecord> getAllTalks();
    
    /**
     * Get talks by event ID
     */
    List<TalkRecord> getTalksByEventId(Long eventId);
    
    /**
     * Get a talk by ID
     */
    Optional<TalkRecord> getTalkById(Long id);
    
    /**
     * Save a talk
     */
    TalkRecord saveTalk(TalkRecord talk, Long eventId);
    
    /**
     * Update a talk
     */
    TalkRecord updateTalk(TalkRecord talk);
    
    /**
     * Delete a talk
     */
    void deleteTalk(Long id);
    
    /**
     * Save multiple talks for an event
     */
    List<TalkRecord> saveTalksForEvent(Long eventId, List<TalkRecord> talks);
    
    /**
     * Delete talks that are not in the provided list for an event
     */
    void deleteRemovedTalks(Long eventId, List<Long> currentTalkIds);
    
    /**
     * Get talks by speaker ID
     */
    List<TalkRecord> getTalksBySpeakerId(Long speakerId);
    
    /**
     * Get the event ID for a talk
     */
    Long getEventIdForTalk(Long talkId);
}