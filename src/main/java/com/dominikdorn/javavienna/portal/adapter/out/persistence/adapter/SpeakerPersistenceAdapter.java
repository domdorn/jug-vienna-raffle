package com.dominikdorn.javavienna.portal.adapter.out.persistence.adapter;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.SpeakerRepository;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.mapper.EntityToDomainMapper;
import com.dominikdorn.javavienna.portal.port.out.SpeakerPort;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SpeakerPersistenceAdapter implements SpeakerPort {
    
    private final SpeakerRepository speakerRepository;
    
    @Override
    public SpeakerRecord save(SpeakerRecord speaker) {
        log.debug("Saving speaker: {}", speaker.name());
        var entity = speaker.id() != null
            ? speakerRepository.findById(speaker.id())
                .map(existing -> EntityToDomainMapper.updateSpeakerEntity(existing, speaker))
                .orElse(EntityToDomainMapper.toSpeakerEntity(speaker))
            : EntityToDomainMapper.toSpeakerEntity(speaker);
        
        var saved = speakerRepository.save(entity);
        log.info("Saved speaker with id: {}", saved.getId());
        return EntityToDomainMapper.toSpeakerRecord(saved);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<SpeakerRecord> findById(Long id) {
        log.debug("Finding speaker by id: {}", id);
        return speakerRepository.findById(id)
            .map(EntityToDomainMapper::toSpeakerRecord);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SpeakerRecord> findAll() {
        log.debug("Finding all speakers");
        return speakerRepository.findAll().stream()
            .map(EntityToDomainMapper::toSpeakerRecord)
            .toList();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SpeakerRecord> findAllActive() {
        log.debug("Finding all active speakers");
        return speakerRepository.findByActiveTrue().stream()
            .map(EntityToDomainMapper::toSpeakerRecord)
            .toList();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SpeakerRecord> searchActive(String searchTerm) {
        log.debug("Searching active speakers with term: {}", searchTerm);
        return speakerRepository.searchActive(searchTerm).stream()
            .map(EntityToDomainMapper::toSpeakerRecord)
            .toList();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<SpeakerRecord> findByName(String name) {
        log.debug("Finding speaker by name: {}", name);
        return speakerRepository.findByNameIgnoreCase(name)
            .map(EntityToDomainMapper::toSpeakerRecord);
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
        
        return EntityToDomainMapper.toSpeakerRecord(saved);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SpeakerRecord> findByIds(List<Long> ids) {
        log.debug("Finding speakers by ids: {}", ids);
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return speakerRepository.findAllById(ids).stream()
            .map(EntityToDomainMapper::toSpeakerRecord)
            .toList();
    }
}