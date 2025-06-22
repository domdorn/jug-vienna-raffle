package com.dominikdorn.javavienna.portal.port.in;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerBadgeRecord;

import java.util.List;

public interface SpeakerBadgeApplicationService {

    List<SpeakerBadgeRecord> getAllBadges();

    List<SpeakerBadgeRecord> getBadgesForSpeaker(Long speakerId);
    void assignBadgesToSpeaker(Long speakerId, List<Long> badgeIds);
}