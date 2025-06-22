package com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.impl;

import com.dominikdorn.javavienna.portal.port.out.SponsorshipLevelPort;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.RemoveSponsorshipLevelUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class RemoveSponsorshipLevelUseCaseImpl implements RemoveSponsorshipLevelUseCase {
    
    private final SponsorshipLevelPort sponsorshipLevelPort;
    
    @Override
    public Result execute(Input input) {
        if (input.level() == null || input.level().isBlank()) {
            return Result.createFailure("Sponsorship level cannot be empty");
        }
        
        String normalizedLevel = input.level().trim();
        
        if (!sponsorshipLevelPort.exists(normalizedLevel)) {
            return Result.createFailure("Sponsorship level not found");
        }
        
        if (sponsorshipLevelPort.isDefaultLevel(normalizedLevel)) {
            return Result.createFailure("Cannot remove default sponsorship level");
        }
        
        if (sponsorshipLevelPort.isInUse(normalizedLevel)) {
            return Result.createFailure("Cannot remove sponsorship level that is in use");
        }
        
        boolean removed = sponsorshipLevelPort.remove(normalizedLevel);
        
        if (removed) {
            return Result.createSuccess();
        } else {
            return Result.createFailure("Failed to remove sponsorship level");
        }
    }
}