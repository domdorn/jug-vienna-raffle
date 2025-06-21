package com.dominikdorn.javavienna.portal.usecase.admin.talk.impl;

import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.port.out.SpeakerPort;
import com.dominikdorn.javavienna.portal.port.out.TalkPort;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.CreateTalkUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateTalkUseCaseImpl implements CreateTalkUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(CreateTalkUseCaseImpl.class);
    
    private final TalkPort talkPort;
    private final EventDraftPort eventDraftPort;
    private final SpeakerPort speakerPort;
    
    @Override
    public Result execute(Input input) {
        try {
            // Validate input
            if (input.eventId() == null) {
                return Result.createFailure("Event ID is required");
            }
            
            if (input.title() == null || input.title().trim().isEmpty()) {
                return Result.createFailure("Talk title is required");
            }
            
            // Check if event exists
            var event = eventDraftPort.findById(input.eventId());
            if (event.isEmpty()) {
                return Result.createFailure("Event not found with ID: " + input.eventId());
            }
            
            // Validate speakers if provided
            if (input.speakerIds() != null && !input.speakerIds().isEmpty()) {
                var speakers = speakerPort.findByIds(input.speakerIds());
                if (speakers.size() != input.speakerIds().size()) {
                    return Result.createFailure("One or more speakers not found");
                }
            }
            
            // Get current talks to determine order position
            List<TalkRecord> existingTalks = talkPort.findByEventId(input.eventId());
            int nextPosition = existingTalks.stream()
                .mapToInt(TalkRecord::orderIndex)
                .max()
                .orElse(0) + 1;
            
            // Create new talk
            TalkRecord newTalk = new TalkRecord(
                null,
                input.title().trim(),
                input.description(),
                60, // Default duration
                nextPosition,
                input.speakerIds() != null ? input.speakerIds() : List.of(),
                "en", // Default language
                "en", // Default language
                LocalDateTime.now(),
                LocalDateTime.now(),
                List.of() // Empty resources
            );
            
            // Save the talk
            TalkRecord savedTalk = talkPort.save(newTalk, input.eventId());
            
            // Update speaker associations if needed
            if (input.speakerIds() != null && !input.speakerIds().isEmpty()) {
                talkPort.updateSpeakers(savedTalk.id(), input.speakerIds());
            }
            
            logger.info("Created new talk '{}' for event {} with ID: {}", 
                savedTalk.title(), input.eventId(), savedTalk.id());
            
            return Result.createSuccess(savedTalk);
            
        } catch (Exception e) {
            logger.error("Error creating talk for event {}", input.eventId(), e);
            return Result.createFailure("Failed to create talk: " + e.getMessage());
        }
    }
}