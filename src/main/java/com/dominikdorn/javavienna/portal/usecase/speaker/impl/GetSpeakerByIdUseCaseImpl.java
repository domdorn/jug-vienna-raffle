package com.dominikdorn.javavienna.portal.usecase.speaker.impl;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.usecase.speaker.GetSpeakerByIdUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetSpeakerByIdUseCaseImpl implements GetSpeakerByIdUseCase {
    
    private final SpeakerWritePort speakerWritePort;
    
    @Override
    public Optional<SpeakerRecord> execute(Input input) {
        if (input.speakerId() == null) {
            return Optional.empty();
        }
        return speakerWritePort.findById(input.speakerId());
    }
}