package com.dominikdorn.javavienna.portal.usecase.admin.badge.impl;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerBadgeRecord;
import com.dominikdorn.javavienna.portal.port.out.SpeakerBadgePort;
import com.dominikdorn.javavienna.portal.usecase.admin.badge.DisplaySpeakerBadgeListUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DisplaySpeakerBadgeListUseCaseImpl implements DisplaySpeakerBadgeListUseCase {
    
    private final SpeakerBadgePort speakerBadgePort;
    
    @Override
    public List<SpeakerBadgeRecord> execute() {
        return speakerBadgePort.findAll();
    }
}