package com.dominikdorn.javavienna.portal.port.in;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;

import java.util.List;
import java.util.Optional;

/**
 * Application service for managing speakers.
 * This service handles all operations related to speakers in the admin interface.
 */
public interface SpeakerApplicationService {
    
    /**
     * Get all speakers
     */
    List<SpeakerRecord> getAllSpeakers();
    
    /**
     * Get all active speakers
     */
    List<SpeakerRecord> getAllActiveSpeakers();
    
    /**
     * Get a speaker by ID
     */
    Optional<SpeakerRecord> getSpeakerById(Long id);
    
    /**
     * Get speakers by IDs
     */
    List<SpeakerRecord> getSpeakersByIds(List<Long> ids);
    
    /**
     * Save a speaker
     */
    SpeakerRecord saveSpeaker(SpeakerRecord speaker);
    
    /**
     * Delete a speaker
     */
    void deleteSpeaker(Long id);
    
    /**
     * Toggle speaker status (active/inactive)
     */
    SpeakerRecord toggleSpeakerStatus(Long id);
    
    /**
     * Search speakers by name
     */
    List<SpeakerRecord> searchSpeakersByName(String name);
    
    /**
     * Check if a speaker exists with the given name (excluding a specific ID)
     */
    boolean existsByNameAndNotId(String name, Long excludeId);
    
    /**
     * Search active speakers by search term
     */
    List<SpeakerRecord> searchActiveSpeakers(String searchTerm);
    
    /**
     * Deactivate a speaker
     */
    SpeakerRecord deactivateSpeaker(Long id);
    
    /**
     * Update badges for a speaker
     */
    void updateSpeakerBadges(Long speakerId, List<Long> badgeIds);
}