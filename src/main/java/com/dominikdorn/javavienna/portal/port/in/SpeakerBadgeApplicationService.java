package com.dominikdorn.javavienna.portal.port.in;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerBadgeRecord;

import java.util.List;
import java.util.Optional;

public interface SpeakerBadgeApplicationService {
    SpeakerBadgeRecord saveBadge(SpeakerBadgeRecord badge);
    Optional<SpeakerBadgeRecord> getBadgeById(Long id);
    List<SpeakerBadgeRecord> getAllBadges();
    void deleteBadge(Long id);
    boolean isBadgeNameUnique(String name, Long excludeId);
    List<SpeakerBadgeRecord> getBadgesForSpeaker(Long speakerId);
    void assignBadgesToSpeaker(Long speakerId, List<Long> badgeIds);
}