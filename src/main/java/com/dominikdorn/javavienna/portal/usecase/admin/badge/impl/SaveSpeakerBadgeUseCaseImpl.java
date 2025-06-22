package com.dominikdorn.javavienna.portal.usecase.admin.badge.impl;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerBadgeRecord;
import com.dominikdorn.javavienna.portal.port.out.SpeakerBadgePort;
import com.dominikdorn.javavienna.portal.usecase.admin.badge.SaveSpeakerBadgeUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class SaveSpeakerBadgeUseCaseImpl implements SaveSpeakerBadgeUseCase {
    
    private final SpeakerBadgePort speakerBadgePort;
    
    @Override
    public Result execute(Input input) {
        try {
            if (input.badge() == null) {
                return Result.createFailure("Badge is required");
            }
            
            SpeakerBadgeRecord badge = input.badge();
            
            // Validate required fields
            if (badge.name() == null || badge.name().trim().isEmpty()) {
                return Result.createFailure("Badge name is required");
            }
            
            // Check for duplicate names
            if (badge.id() == null) {
                // New badge
                if (speakerBadgePort.existsByName(badge.name())) {
                    return Result.createFailure("A badge with this name already exists");
                }
            } else {
                // Updating existing badge
                if (speakerBadgePort.existsByNameAndNotId(badge.name(), badge.id())) {
                    return Result.createFailure("A badge with this name already exists");
                }
            }
            
            // Save the badge
            SpeakerBadgeRecord savedBadge = speakerBadgePort.save(badge);
            
            return Result.createSuccess(savedBadge);
        } catch (Exception e) {
            return Result.createFailure("Failed to save badge: " + e.getMessage());
        }
    }
}