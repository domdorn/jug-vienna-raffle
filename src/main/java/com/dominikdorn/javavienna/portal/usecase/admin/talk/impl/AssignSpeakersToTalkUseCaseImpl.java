package com.dominikdorn.javavienna.portal.usecase.admin.talk.impl;

import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.AssignSpeakersToTalkUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AssignSpeakersToTalkUseCaseImpl implements AssignSpeakersToTalkUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(AssignSpeakersToTalkUseCaseImpl.class);
    
    private final TalkWritePort talkWritePort;
    private final SpeakerWritePort speakerWritePort;
    
    @Override
    public Result execute(Input input) {
        try {
            // Validate input
            if (input.talkId() == null) {
                return Result.createFailure("Talk ID is required");
            }
            
            // Check if talk exists
            var talk = talkWritePort.findById(input.talkId());
            if (talk.isEmpty()) {
                return Result.createFailure("Talk not found with ID: " + input.talkId());
            }
            
            // Validate speakers if provided
            if (input.speakerIds() != null && !input.speakerIds().isEmpty()) {
                var speakers = speakerWritePort.findByIds(input.speakerIds());
                if (speakers.size() != input.speakerIds().size()) {
                    return Result.createFailure("One or more speakers not found");
                }
                
                // Check if all speakers are active
                var inactiveSpeakers = speakers.stream()
                    .filter(speaker -> !speaker.active())
                    .toList();
                
                if (!inactiveSpeakers.isEmpty()) {
                    String names = inactiveSpeakers.stream()
                        .map(s -> s.name())
                        .reduce((a, b) -> a + ", " + b)
                        .orElse("");
                    return Result.createFailure("Cannot assign inactive speakers: " + names);
                }
            }
            
            // Update speaker assignments
            talkWritePort.assignSpeakers(input.talkId(), 
                input.speakerIds() != null ? input.speakerIds() : java.util.List.of());
            
            int speakerCount = input.speakerIds() != null ? input.speakerIds().size() : 0;
            
            logger.info("Assigned {} speakers to talk '{}' (ID: {})", 
                speakerCount, talk.get().title(), input.talkId());
            
            return Result.createSuccess(speakerCount);
            
        } catch (Exception e) {
            logger.error("Error assigning speakers to talk {}", input.talkId(), e);
            return Result.createFailure("Failed to assign speakers: " + e.getMessage());
        }
    }
}