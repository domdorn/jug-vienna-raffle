package com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.impl;

import com.dominikdorn.javavienna.portal.port.out.SponsorshipLevelPort;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.CheckSponsorshipLevelExistsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CheckSponsorshipLevelExistsUseCaseImpl implements CheckSponsorshipLevelExistsUseCase {
    
    private final SponsorshipLevelPort sponsorshipLevelPort;
    
    @Override
    public boolean execute(Input input) {
        if (input.level() == null || input.level().isBlank()) {
            return false;
        }
        
        return sponsorshipLevelPort.exists(input.level().trim());
    }
}