package com.dominikdorn.javavienna.portal.usecase.admin.speaker.impl;

import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.ManageSpeakerBadgesUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ManageSpeakerBadgesUseCaseImpl implements ManageSpeakerBadgesUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(ManageSpeakerBadgesUseCaseImpl.class);
    
    private final SpeakerWritePort speakerWritePort;
    
    @Override
    public Result execute(Input input) {
        try {
            if (input.speakerId() == null) {
                return Result.createFailure("Speaker ID is required");
            }
            
            // Check if speaker exists
            var speaker = speakerWritePort.findById(input.speakerId());
            if (speaker.isEmpty()) {
                return Result.createFailure("Speaker not found with ID: " + input.speakerId());
            }
            
            // Update speaker badges
            speakerWritePort.updateSpeakerBadges(input.speakerId(), input.badgeIds());
            
            int badgeCount = input.badgeIds() != null ? input.badgeIds().size() : 0;
            logger.info("Updated badges for speaker {}: {} badges assigned", input.speakerId(), badgeCount);
            
            return Result.createSuccess(badgeCount);
            
        } catch (Exception e) {
            logger.error("Error managing badges for speaker {}", input.speakerId(), e);
            return Result.createFailure("Failed to update speaker badges: " + e.getMessage());
        }
    }
}