package com.dominikdorn.javavienna.portal.usecase.speaker.impl;

import com.dominikdorn.javavienna.portal.port.out.SpeakerPort;
import com.dominikdorn.javavienna.portal.usecase.speaker.CheckSpeakerNameExistsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CheckSpeakerNameExistsUseCaseImpl implements CheckSpeakerNameExistsUseCase {
    
    private final SpeakerPort speakerPort;
    
    @Override
    public boolean execute(Input input) {
        if (input.name() == null || input.name().trim().isEmpty()) {
            return false;
        }
        
        return speakerPort.existsByNameAndNotId(input.name(), input.excludeId());
    }
}