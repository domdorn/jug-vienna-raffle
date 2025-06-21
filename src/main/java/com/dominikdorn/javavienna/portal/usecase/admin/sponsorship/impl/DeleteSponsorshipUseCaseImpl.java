package com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.impl;

import com.dominikdorn.javavienna.portal.port.in.SponsorshipApplicationService;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.DeleteSponsorshipUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DeleteSponsorshipUseCaseImpl implements DeleteSponsorshipUseCase {
    
    private final SponsorshipApplicationService sponsorshipApplicationService;
    
    public DeleteSponsorshipUseCaseImpl(SponsorshipApplicationService sponsorshipApplicationService) {
        this.sponsorshipApplicationService = sponsorshipApplicationService;
    }
    
    @Override
    public Result execute(Input input) {
        try {
            // Validate input
            if (input.sponsorshipId() == null) {
                return Result.deleteFailure("Sponsorship ID is required");
            }
            
            // Check if the sponsorship exists
            var sponsorshipOpt = sponsorshipApplicationService.getSponsorshipById(input.sponsorshipId());
            if (sponsorshipOpt.isEmpty()) {
                return Result.deleteFailure("Sponsorship not found");
            }
            
            var sponsorship = sponsorshipOpt.get();
            
            // Check if sponsorship is currently active
            if (sponsorship.isActive()) {
                return Result.deleteFailure("Cannot delete an active sponsorship. Please update the end date first.");
            }
            
            // Delete the sponsorship
            sponsorshipApplicationService.deleteSponsorship(input.sponsorshipId());
            
            return Result.deleteSuccess();
        } catch (Exception e) {
            return Result.deleteFailure("Failed to delete sponsorship: " + e.getMessage());
        }
    }
}