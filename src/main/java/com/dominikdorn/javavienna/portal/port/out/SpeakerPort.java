package com.dominikdorn.javavienna.portal.port.out;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;

import java.util.List;
import java.util.Optional;

public interface SpeakerPort {
    
    SpeakerRecord save(SpeakerRecord speaker);
    
    Optional<SpeakerRecord> findById(Long id);
    
    List<SpeakerRecord> findAll();
    
    List<SpeakerRecord> findAllActive();
    
    List<SpeakerRecord> searchActive(String searchTerm);
    
    Optional<SpeakerRecord> findByName(String name);
    
    boolean existsByNameAndNotId(String name, Long excludeId);
    
    void deleteById(Long id);
    
    SpeakerRecord deactivate(Long id);
    
    List<SpeakerRecord> findByIds(List<Long> ids);
    
    void updateSpeakerBadges(Long speakerId, List<Long> badgeIds);
}