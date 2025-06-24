package com.dominikdorn.javavienna.portal.usecase.admin.speaker.impl;

import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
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
    
    private final SpeakerWritePort speakerWritePort;
    
    @Override
    public Result execute(Long speakerId) {
        try {
            if (speakerId == null) {
                return Result.createFailure("Speaker ID is required");
            }
            
            // Check if speaker exists
            var speaker = speakerWritePort.findById(speakerId);
            if (speaker.isEmpty()) {
                return Result.createFailure("Speaker not found with ID: " + speakerId);
            }
            
            // Deactivate the speaker (soft delete)
            boolean deactivated = speakerWritePort.deactivate(speakerId);
            if (!deactivated) {
                return Result.createFailure("Failed to deactivate speaker");
            }
            
            logger.info("Deactivated speaker with ID: {}", speakerId);
            
            return Result.createSuccess();
            
        } catch (Exception e) {
            logger.error("Error deactivating speaker with ID: {}", speakerId, e);
            return Result.createFailure("Failed to deactivate speaker: " + e.getMessage());
        }
    }
}