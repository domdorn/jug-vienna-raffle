package com.dominikdorn.javavienna.portal.port.out;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerBadgeRecord;

import java.util.List;
import java.util.Optional;

public interface SpeakerBadgePort {
    SpeakerBadgeRecord save(SpeakerBadgeRecord badge);
    Optional<SpeakerBadgeRecord> findById(Long id);
    List<SpeakerBadgeRecord> findAll();
    Optional<SpeakerBadgeRecord> findByName(String name);
    boolean existsByName(String name);
    boolean existsByNameAndNotId(String name, Long excludeId);
    void deleteById(Long id);
    List<SpeakerBadgeRecord> findBySpeakerId(Long speakerId);
}