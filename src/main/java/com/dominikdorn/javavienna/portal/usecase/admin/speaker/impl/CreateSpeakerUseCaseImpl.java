package com.dominikdorn.javavienna.portal.usecase.admin.speaker.impl;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.CreateSpeakerUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateSpeakerUseCaseImpl implements CreateSpeakerUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(CreateSpeakerUseCaseImpl.class);
    
    private final SpeakerWritePort speakerWritePort;
    
    @Override
    public Result execute(Input input) {
        try {
            // Validate required fields
            if (input.name() == null || input.name().trim().isEmpty()) {
                return Result.createFailure("Speaker name is required");
            }
            
            // Check if speaker with same name already exists
            var existingSpeaker = speakerWritePort.findByName(input.name().trim());
            if (existingSpeaker.isPresent()) {
                return Result.createFailure("A speaker with this name already exists");
            }
            
            // Create new speaker record
            SpeakerRecord newSpeaker = new SpeakerRecord(
                null,
                input.name().trim(),
                input.bio(),
                input.profilePicUrl(),
                input.profileImageUuid(),
                input.linkedinUrl(),
                input.twitterHandle(),
                input.githubHandle(),
                input.websiteUrl(),
                input.active(),
                java.time.LocalDateTime.now(),
                java.time.LocalDateTime.now()
            );
            
            // Save the speaker
            SpeakerRecord savedSpeaker = speakerWritePort.save(newSpeaker);
            
            logger.info("Created new speaker with ID: {}", savedSpeaker.id());
            
            return Result.createSuccess(savedSpeaker);
            
        } catch (Exception e) {
            logger.error("Error creating speaker", e);
            return Result.createFailure("Failed to create speaker: " + e.getMessage());
        }
    }
}