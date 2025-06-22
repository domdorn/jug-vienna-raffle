package com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.impl;

import com.dominikdorn.javavienna.portal.port.out.SponsorshipLevelPort;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.GetSponsorshipLevelsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetSponsorshipLevelsUseCaseImpl implements GetSponsorshipLevelsUseCase {
    
    private final SponsorshipLevelPort sponsorshipLevelPort;
    
    @Override
    public List<String> execute() {
        return sponsorshipLevelPort.findAll()
            .stream()
            .sorted()
            .toList();
    }
}