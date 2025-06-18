package com.vaadin.demo.application.application.port.out;

import com.vaadin.demo.application.domain.model.SpeakerRecord;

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
}