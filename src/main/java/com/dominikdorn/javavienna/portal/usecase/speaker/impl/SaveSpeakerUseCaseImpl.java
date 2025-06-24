package com.dominikdorn.javavienna.portal.usecase.speaker.impl;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.usecase.speaker.SaveSpeakerUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class SaveSpeakerUseCaseImpl implements SaveSpeakerUseCase {
    
    private final SpeakerWritePort speakerWritePort;
    
    @Override
    public Result execute(Input input) {
        if (input.speaker() == null) {
            return Result.createFailure("Speaker cannot be null");
        }
        
        try {
            SpeakerRecord savedSpeaker = speakerWritePort.save(input.speaker());
            return Result.createSuccess(savedSpeaker);
        } catch (Exception e) {
            return Result.createFailure("Failed to save speaker: " + e.getMessage());
        }
    }
}