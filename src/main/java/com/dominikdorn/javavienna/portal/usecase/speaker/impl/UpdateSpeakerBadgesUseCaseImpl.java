package com.dominikdorn.javavienna.portal.usecase.speaker.impl;

import com.dominikdorn.javavienna.portal.port.out.SpeakerPort;
import com.dominikdorn.javavienna.portal.usecase.speaker.UpdateSpeakerBadgesUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateSpeakerBadgesUseCaseImpl implements UpdateSpeakerBadgesUseCase {
    
    private final SpeakerPort speakerPort;
    
    @Override
    public void execute(Input input) {
        if (input.speakerId() != null && input.badgeIds() != null) {
            speakerPort.updateSpeakerBadges(input.speakerId(), input.badgeIds());
        }
    }
}