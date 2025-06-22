package com.dominikdorn.javavienna.portal.usecase.admin.badge.impl;

import com.dominikdorn.javavienna.portal.port.out.SpeakerBadgePort;
import com.dominikdorn.javavienna.portal.usecase.admin.badge.CheckBadgeNameUniqueUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CheckBadgeNameUniqueUseCaseImpl implements CheckBadgeNameUniqueUseCase {
    
    private final SpeakerBadgePort speakerBadgePort;
    
    @Override
    public boolean execute(Input input) {
        if (input.name() == null || input.name().trim().isEmpty()) {
            return false;
        }
        
        if (input.excludeId() == null) {
            // Check if name exists at all
            return !speakerBadgePort.existsByName(input.name());
        } else {
            // Check if name exists excluding the given ID
            return !speakerBadgePort.existsByNameAndNotId(input.name(), input.excludeId());
        }
    }
}