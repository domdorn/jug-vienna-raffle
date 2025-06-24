package com.dominikdorn.javavienna.portal.usecase.speaker.impl;

import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.usecase.speaker.UpdateSpeakerBadgesUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateSpeakerBadgesUseCaseImpl implements UpdateSpeakerBadgesUseCase {
    
    private final SpeakerWritePort speakerWritePort;
    
    @Override
    public void execute(Input input) {
        if (input.speakerId() != null && input.badgeIds() != null) {
            speakerWritePort.updateSpeakerBadges(input.speakerId(), input.badgeIds());
        }
    }
}