package com.dominikdorn.javavienna.portal.application.service;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerBadgeRecord;
import com.dominikdorn.javavienna.portal.port.in.SpeakerBadgeApplicationService;
import com.dominikdorn.javavienna.portal.port.out.SpeakerBadgePort;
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
public class SpeakerBadgeApplicationServiceImpl implements SpeakerBadgeApplicationService {
    
    private final SpeakerBadgePort badgePort;
    private final SpeakerPort speakerPort;
    
    @Override
    @Transactional
    public SpeakerBadgeRecord saveBadge(SpeakerBadgeRecord badge) {
        log.debug("Saving speaker badge: {}", badge.name());
        
        // Validate uniqueness
        if (badge.id() == null && badgePort.existsByName(badge.name())) {
            throw new IllegalArgumentException("Badge with name '" + badge.name() + "' already exists");
        } else if (badge.id() != null && badgePort.existsByNameAndNotId(badge.name(), badge.id())) {
            throw new IllegalArgumentException("Badge with name '" + badge.name() + "' already exists");
        }
        
        return badgePort.save(badge);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<SpeakerBadgeRecord> getBadgeById(Long id) {
        log.debug("Getting speaker badge by id: {}", id);
        return badgePort.findById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SpeakerBadgeRecord> getAllBadges() {
        log.debug("Getting all speaker badges");
        return badgePort.findAll();
    }
    
    @Override
    @Transactional
    public void deleteBadge(Long id) {
        log.debug("Deleting speaker badge: {}", id);
        badgePort.deleteById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isBadgeNameUnique(String name, Long excludeId) {
        log.debug("Checking badge name uniqueness: {}", name);
        if (excludeId == null) {
            return !badgePort.existsByName(name);
        } else {
            return !badgePort.existsByNameAndNotId(name, excludeId);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SpeakerBadgeRecord> getBadgesForSpeaker(Long speakerId) {
        log.debug("Getting badges for speaker: {}", speakerId);
        return badgePort.findBySpeakerId(speakerId);
    }
    
    @Override
    @Transactional
    public void assignBadgesToSpeaker(Long speakerId, List<Long> badgeIds) {
        log.debug("Assigning badges {} to speaker: {}", badgeIds, speakerId);
        
        // This will be implemented when we update the speaker service
        // For now, this is a placeholder
        throw new UnsupportedOperationException("Badge assignment will be implemented in SpeakerApplicationService");
    }
}