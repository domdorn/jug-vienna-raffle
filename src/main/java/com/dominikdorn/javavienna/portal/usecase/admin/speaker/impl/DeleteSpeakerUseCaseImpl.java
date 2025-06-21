package com.dominikdorn.javavienna.portal.usecase.admin.speaker.impl;

import com.dominikdorn.javavienna.portal.port.out.SpeakerPort;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.DeleteSpeakerUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class DeleteSpeakerUseCaseImpl implements DeleteSpeakerUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(DeleteSpeakerUseCaseImpl.class);
    
    private final SpeakerPort speakerPort;
    
    @Override
    public Result execute(Long speakerId) {
        try {
            if (speakerId == null) {
                return Result.createFailure("Speaker ID is required");
            }
            
            // Check if speaker exists
            var speaker = speakerPort.findById(speakerId);
            if (speaker.isEmpty()) {
                return Result.createFailure("Speaker not found with ID: " + speakerId);
            }
            
            // Deactivate the speaker (soft delete)
            speakerPort.deactivate(speakerId);
            
            logger.info("Deactivated speaker with ID: {}", speakerId);
            
            return Result.createSuccess();
            
        } catch (Exception e) {
            logger.error("Error deactivating speaker with ID: {}", speakerId, e);
            return Result.createFailure("Failed to deactivate speaker: " + e.getMessage());
        }
    }
}