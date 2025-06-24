package com.dominikdorn.javavienna.portal.usecase.speaker.impl;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.usecase.speaker.GetAllActiveSpeakersUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetAllActiveSpeakersUseCaseImpl implements GetAllActiveSpeakersUseCase {
    
    private final SpeakerWritePort speakerWritePort;
    
    @Override
    public List<SpeakerRecord> execute() {
        return speakerWritePort.findAllActive();
    }
}