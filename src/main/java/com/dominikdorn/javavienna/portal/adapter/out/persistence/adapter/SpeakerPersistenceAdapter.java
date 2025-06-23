package com.dominikdorn.javavienna.portal.adapter.out.persistence.adapter;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.SpeakerBadge;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Image;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.ImageRepository;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.SpeakerBadgeRepository;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.SpeakerRepository;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.mapper.EntityToDomainMapper;
import com.dominikdorn.javavienna.portal.port.out.SpeakerPort;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SpeakerPersistenceAdapter implements SpeakerPort {
    
    private final SpeakerRepository speakerRepository;
    private final SpeakerBadgeRepository badgeRepository;
    private final ImageRepository imageRepository;
    private final EntityToDomainMapper mapper;
    
    @Override
    public SpeakerRecord save(SpeakerRecord speaker) {
        log.info("Saving speaker: {} with profileImageUuid: {}, profilePicUrl: {}", 
            speaker.name(), speaker.profileImageUuid(), speaker.profilePicUrl());
        var entity = speaker.id() != null
            ? speakerRepository.findById(speaker.id())
                .map(existing -> mapper.updateSpeakerEntity(existing, speaker))
                .orElse(mapper.toSpeakerEntity(speaker))
            : mapper.toSpeakerEntity(speaker);
        
        // Handle profileImage relationship
        if (speaker.profileImageUuid() != null) {
            Image image = imageRepository.findByUuid(speaker.profileImageUuid())
                .orElse(null);
            entity.setProfileImage(image);
            log.info("Set profileImage with UUID: {}", speaker.profileImageUuid());
        } else {
            entity.setProfileImage(null);
            log.info("Cleared profileImage");
        }
        
        log.info("Entity before save - profileImage: {}, profilePicUrl: {}", 
            entity.getProfileImage() != null ? entity.getProfileImage().getUuid() : null, 
            entity.getProfilePicUrl());
        
        var saved = speakerRepository.save(entity);
        log.info("Saved speaker with id: {}, profileImageUuid: {}, profilePicUrl: {}", 
            saved.getId(), 
            saved.getProfileImage() != null ? saved.getProfileImage().getUuid() : null, 
            saved.getProfilePicUrl());
        return mapper.toSpeakerRecord(saved);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<SpeakerRecord> findById(Long id) {
        log.debug("Finding speaker by id: {}", id);
        return speakerRepository.findById(id)
            .map(mapper::toSpeakerRecord);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SpeakerRecord> findAll() {
        log.debug("Finding all speakers");
        return speakerRepository.findAll().stream()
            .map(mapper::toSpeakerRecord)
            .toList();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SpeakerRecord> findAllActive() {
        log.debug("Finding all active speakers");
        return speakerRepository.findByActiveTrue().stream()
            .map(mapper::toSpeakerRecord)
            .toList();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SpeakerRecord> searchActive(String searchTerm) {
        log.debug("Searching active speakers with term: {}", searchTerm);
        return speakerRepository.searchActive(searchTerm).stream()
            .map(mapper::toSpeakerRecord)
            .toList();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<SpeakerRecord> findByName(String name) {
        log.debug("Finding speaker by name: {}", name);
        return speakerRepository.findByNameIgnoreCase(name)
            .map(mapper::toSpeakerRecord);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsByNameAndNotId(String name, Long excludeId) {
        log.debug("Checking if speaker exists with name: {} (excluding id: {})", name, excludeId);
        return excludeId != null
            ? speakerRepository.existsByNameIgnoreCaseAndIdNot(name, excludeId)
            : speakerRepository.findByNameIgnoreCase(name).isPresent();
    }
    
    @Override
    public void deleteById(Long id) {
        log.info("Deleting speaker with id: {}", id);
        speakerRepository.deleteById(id);
    }
    
    @Override
    public SpeakerRecord deactivate(Long id) {
        log.info("Deactivating speaker with id: {}", id);
        var speaker = speakerRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Speaker not found with id: " + id));
        
        speaker.setActive(false);
        speaker.setUpdatedAt(LocalDateTime.now());
        var saved = speakerRepository.save(speaker);
        
        return mapper.toSpeakerRecord(saved);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SpeakerRecord> findByIds(List<Long> ids) {
        log.debug("Finding speakers by ids: {}", ids);
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return speakerRepository.findAllById(ids).stream()
            .map(mapper::toSpeakerRecord)
            .toList();
    }
    
    @Override
    @Transactional
    public void updateSpeakerBadges(Long speakerId, List<Long> badgeIds) {
        log.debug("Updating badges for speaker: {} with badge IDs: {}", speakerId, badgeIds);
        
        var speaker = speakerRepository.findById(speakerId)
            .orElseThrow(() -> new IllegalArgumentException("Speaker not found with id: " + speakerId));
        
        // Clear existing badges
        speaker.getBadges().clear();
        
        // Add new badges
        if (badgeIds != null && !badgeIds.isEmpty()) {
            Set<SpeakerBadge> badges = new HashSet<>(badgeRepository.findAllById(badgeIds));
            speaker.setBadges(badges);
        }
        
        speakerRepository.save(speaker);
        log.info("Updated badges for speaker: {}", speakerId);
    }
}