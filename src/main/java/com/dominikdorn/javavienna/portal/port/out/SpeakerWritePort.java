package com.dominikdorn.javavienna.portal.port.out;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import java.util.List;
import java.util.Optional;

/**
 * Port for speaker write operations using JDBI.
 */
public interface SpeakerWritePort {
    
    /**
     * Save a new speaker.
     * @param speaker the speaker to save (id should be null)
     * @return the saved speaker with generated id
     */
    SpeakerRecord save(SpeakerRecord speaker);
    
    /**
     * Update an existing speaker.
     * @param speaker the speaker to update (id must not be null)
     * @return the updated speaker
     */
    SpeakerRecord update(SpeakerRecord speaker);
    
    /**
     * Delete a speaker by id.
     * @param speakerId the id of the speaker to delete
     * @return true if deleted, false if not found
     */
    boolean deleteById(Long speakerId);
    
    /**
     * Deactivate a speaker (soft delete).
     * @param speakerId the id of the speaker to deactivate
     * @return true if deactivated, false if not found
     */
    boolean deactivate(Long speakerId);
    
    /**
     * Find a speaker by name.
     * @param name the exact name to search for
     * @return the speaker if found
     */
    Optional<SpeakerRecord> findByName(String name);
    
    /**
     * Find a speaker by id.
     * @param id the speaker id
     * @return the speaker if found
     */
    Optional<SpeakerRecord> findById(Long id);
    
    /**
     * Find speakers by ids.
     * @param ids the speaker ids
     * @return list of found speakers
     */
    List<SpeakerRecord> findByIds(List<Long> ids);
    
    /**
     * Find all speakers.
     * @return all speakers
     */
    List<SpeakerRecord> findAll();
    
    /**
     * Find all active speakers.
     * @return all active speakers
     */
    List<SpeakerRecord> findAllActive();
    
    /**
     * Search active speakers by term.
     * @param searchTerm the search term
     * @return list of matching active speakers
     */
    List<SpeakerRecord> searchActive(String searchTerm);
    
    /**
     * Check if a speaker name exists.
     * @param name the name to check
     * @return true if exists
     */
    boolean existsByName(String name);
    
    /**
     * Check if a speaker name exists excluding a specific id.
     * @param name the name to check
     * @param excludeId the id to exclude from the check
     * @return true if exists
     */
    boolean existsByNameAndNotId(String name, Long excludeId);
    
    /**
     * Update speaker badges.
     * @param speakerId the speaker id
     * @param badgeIds the badge ids to associate with the speaker
     */
    void updateSpeakerBadges(Long speakerId, List<Long> badgeIds);
}