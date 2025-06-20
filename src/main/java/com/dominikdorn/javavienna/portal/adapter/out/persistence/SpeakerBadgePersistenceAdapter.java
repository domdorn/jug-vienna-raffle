package com.dominikdorn.javavienna.portal.adapter.out.persistence;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.SpeakerBadge;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.mapper.EntityToDomainMapper;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.SpeakerBadgeRepository;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerBadgeRecord;
import com.dominikdorn.javavienna.portal.port.out.SpeakerBadgePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class SpeakerBadgePersistenceAdapter implements SpeakerBadgePort {
    
    private final SpeakerBadgeRepository badgeRepository;
    private final EntityToDomainMapper mapper;
    
    @Override
    public SpeakerBadgeRecord save(SpeakerBadgeRecord badge) {
        log.debug("Saving speaker badge: {}", badge.name());
        
        SpeakerBadge entity;
        if (badge.id() != null) {
            entity = badgeRepository.findById(badge.id())
                .orElseThrow(() -> new IllegalArgumentException("SpeakerBadge not found with id: " + badge.id()));
            mapper.updateSpeakerBadgeEntity(entity, badge);
        } else {
            entity = mapper.toSpeakerBadgeEntity(badge);
        }
        
        SpeakerBadge saved = badgeRepository.save(entity);
        return mapper.toSpeakerBadgeRecord(saved);
    }
    
    @Override
    public Optional<SpeakerBadgeRecord> findById(Long id) {
        log.debug("Finding speaker badge by id: {}", id);
        return badgeRepository.findById(id)
            .map(mapper::toSpeakerBadgeRecord);
    }
    
    @Override
    public List<SpeakerBadgeRecord> findAll() {
        log.debug("Finding all speaker badges");
        return badgeRepository.findAllOrderByName().stream()
            .map(mapper::toSpeakerBadgeRecord)
            .collect(Collectors.toList());
    }
    
    @Override
    public Optional<SpeakerBadgeRecord> findByName(String name) {
        log.debug("Finding speaker badge by name: {}", name);
        return badgeRepository.findByName(name)
            .map(mapper::toSpeakerBadgeRecord);
    }
    
    @Override
    public boolean existsByName(String name) {
        log.debug("Checking if speaker badge exists with name: {}", name);
        return badgeRepository.existsByName(name);
    }
    
    @Override
    public boolean existsByNameAndNotId(String name, Long excludeId) {
        log.debug("Checking if speaker badge exists with name: {} (excluding id: {})", name, excludeId);
        return badgeRepository.existsByNameAndIdNot(name, excludeId);
    }
    
    @Override
    public void deleteById(Long id) {
        log.debug("Deleting speaker badge: {}", id);
        badgeRepository.deleteById(id);
    }
    
    @Override
    public List<SpeakerBadgeRecord> findBySpeakerId(Long speakerId) {
        log.debug("Finding badges for speaker: {}", speakerId);
        return badgeRepository.findBySpeakerId(speakerId).stream()
            .map(mapper::toSpeakerBadgeRecord)
            .collect(Collectors.toList());
    }
}