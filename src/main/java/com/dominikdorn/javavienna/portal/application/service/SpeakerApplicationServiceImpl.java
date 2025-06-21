package com.dominikdorn.javavienna.portal.application.service;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.port.in.SpeakerApplicationService;
import com.dominikdorn.javavienna.portal.port.out.SpeakerPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SpeakerApplicationServiceImpl implements SpeakerApplicationService {
    
    private final SpeakerPort speakerPort;
    
    @Override
    @Transactional(readOnly = true)
    public List<SpeakerRecord> getAllSpeakers() {
        log.debug("Getting all speakers");
        return speakerPort.findAll();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SpeakerRecord> getAllActiveSpeakers() {
        log.debug("Getting all active speakers");
        return speakerPort.findAllActive();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<SpeakerRecord> getSpeakerById(Long id) {
        log.debug("Getting speaker by id: {}", id);
        return speakerPort.findById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SpeakerRecord> getSpeakersByIds(List<Long> ids) {
        log.debug("Getting speakers by ids: {}", ids);
        return speakerPort.findByIds(ids);
    }
    
    @Override
    @Transactional
    public SpeakerRecord saveSpeaker(SpeakerRecord speaker) {
        log.debug("Saving speaker: {}", speaker.name());
        return speakerPort.save(speaker);
    }
    
    @Override
    @Transactional
    public void deleteSpeaker(Long id) {
        log.debug("Deleting speaker with id: {}", id);
        speakerPort.deleteById(id);
    }
    
    @Override
    @Transactional
    public SpeakerRecord toggleSpeakerStatus(Long id) {
        log.debug("Toggling speaker status for id: {}", id);
        SpeakerRecord speaker = speakerPort.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Speaker not found: " + id));
        
        // Toggle the active status
        SpeakerRecord updatedSpeaker = speaker.active() ? speaker.deactivate() : 
            new SpeakerRecord(
                speaker.id(),
                speaker.name(),
                speaker.bio(),
                speaker.profilePicUrl(),
                speaker.linkedinUrl(),
                speaker.twitterHandle(),
                speaker.githubHandle(),
                speaker.websiteUrl(),
                true, // Reactivate
                speaker.createdAt(),
                speaker.updatedAt()
            );
        
        return speakerPort.save(updatedSpeaker);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SpeakerRecord> searchSpeakersByName(String name) {
        log.debug("Searching speakers by name: {}", name);
        return speakerPort.findAll().stream()
            .filter(speaker -> speaker.name().toLowerCase().contains(name.toLowerCase()))
            .toList();
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsByNameAndNotId(String name, Long excludeId) {
        log.debug("Checking if speaker exists with name {} excluding id {}", name, excludeId);
        return speakerPort.existsByNameAndNotId(name, excludeId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SpeakerRecord> searchActiveSpeakers(String searchTerm) {
        log.debug("Searching active speakers with term: {}", searchTerm);
        return speakerPort.searchActive(searchTerm);
    }
    
    @Override
    @Transactional
    public SpeakerRecord deactivateSpeaker(Long id) {
        log.debug("Deactivating speaker with id: {}", id);
        return speakerPort.deactivate(id);
    }
    
    @Override
    @Transactional
    public void updateSpeakerBadges(Long speakerId, List<Long> badgeIds) {
        log.debug("Updating badges for speaker: {} with badge IDs: {}", speakerId, badgeIds);
        speakerPort.updateSpeakerBadges(speakerId, badgeIds);
    }
}