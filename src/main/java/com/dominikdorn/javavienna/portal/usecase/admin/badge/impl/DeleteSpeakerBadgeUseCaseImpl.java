package com.dominikdorn.javavienna.portal.usecase.admin.badge.impl;

import com.dominikdorn.javavienna.portal.port.out.SpeakerBadgePort;
import com.dominikdorn.javavienna.portal.usecase.admin.badge.DeleteSpeakerBadgeUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class DeleteSpeakerBadgeUseCaseImpl implements DeleteSpeakerBadgeUseCase {
    
    private final SpeakerBadgePort speakerBadgePort;
    
    @Override
    public Result execute(Input input) {
        try {
            if (input.badgeId() == null) {
                return Result.createFailure("Badge ID is required");
            }
            
            // Check if badge exists
            var badgeOpt = speakerBadgePort.findById(input.badgeId());
            if (badgeOpt.isEmpty()) {
                return Result.createFailure("Badge not found");
            }
            
            // Delete the badge
            speakerBadgePort.deleteById(input.badgeId());
            
            return Result.createSuccess();
        } catch (Exception e) {
            return Result.createFailure("Failed to delete badge: " + e.getMessage());
        }
    }
}