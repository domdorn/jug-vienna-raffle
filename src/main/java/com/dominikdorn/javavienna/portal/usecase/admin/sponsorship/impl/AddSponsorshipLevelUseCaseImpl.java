package com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.impl;

import com.dominikdorn.javavienna.portal.port.out.SponsorshipLevelPort;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.AddSponsorshipLevelUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AddSponsorshipLevelUseCaseImpl implements AddSponsorshipLevelUseCase {
    
    private final SponsorshipLevelPort sponsorshipLevelPort;
    
    @Override
    public Result execute(Input input) {
        if (input.level() == null || input.level().isBlank()) {
            return Result.createFailure("Sponsorship level cannot be empty");
        }
        
        String normalizedLevel = input.level().trim();
        
        if (sponsorshipLevelPort.exists(normalizedLevel)) {
            return Result.createFailure("Sponsorship level already exists");
        }
        
        boolean added = sponsorshipLevelPort.add(normalizedLevel);
        
        if (added) {
            return Result.createSuccess();
        } else {
            return Result.createFailure("Failed to add sponsorship level");
        }
    }
}