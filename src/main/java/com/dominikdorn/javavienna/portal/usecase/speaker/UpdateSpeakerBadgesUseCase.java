package com.dominikdorn.javavienna.portal.usecase.speaker;

import java.util.List;

public interface UpdateSpeakerBadgesUseCase {
    void execute(Input input);
    
    record Input(Long speakerId, List<Long> badgeIds) {}
}