package com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.impl;

import com.dominikdorn.javavienna.portal.domain.model.SponsorshipRecord;
import com.dominikdorn.javavienna.portal.port.in.CompanyApplicationService;
import com.dominikdorn.javavienna.portal.port.in.SponsorshipApplicationService;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.UpdateSponsorshipUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UpdateSponsorshipUseCaseImpl implements UpdateSponsorshipUseCase {
    
    private final SponsorshipApplicationService sponsorshipApplicationService;
    private final CompanyApplicationService companyApplicationService;
    
    public UpdateSponsorshipUseCaseImpl(
            SponsorshipApplicationService sponsorshipApplicationService,
            CompanyApplicationService companyApplicationService) {
        this.sponsorshipApplicationService = sponsorshipApplicationService;
        this.companyApplicationService = companyApplicationService;
    }
    
    @Override
    public Result execute(Input input) {
        try {
            // Validate input
            if (input.sponsorshipId() == null) {
                return Result.updateFailure("Sponsorship ID is required");
            }
            
            if (input.companyId() == null) {
                return Result.updateFailure("Company ID is required");
            }
            
            if (input.sponsorshipLevel() == null || input.sponsorshipLevel().isBlank()) {
                return Result.updateFailure("Sponsorship level is required");
            }
            
            // Find the sponsorship to update
            var sponsorshipOpt = sponsorshipApplicationService.getSponsorshipById(input.sponsorshipId());
            if (sponsorshipOpt.isEmpty()) {
                return Result.updateFailure("Sponsorship not found");
            }
            
            // Validate company exists
            var companyOpt = companyApplicationService.getCompanyById(input.companyId());
            if (companyOpt.isEmpty()) {
                return Result.updateFailure("Company not found");
            }
            
            // Validate date logic
            if (input.toDate() != null && input.fromDate() != null && 
                input.toDate().isBefore(input.fromDate())) {
                return Result.updateFailure("End date cannot be before start date");
            }
            
            // Check for overlapping sponsorships (excluding current sponsorship)
            var existingSponsorships = sponsorshipApplicationService.getSponsorshipsByCompany(input.companyId());
            for (SponsorshipRecord existing : existingSponsorships) {
                if (!existing.id().equals(input.sponsorshipId()) && 
                    datesOverlap(existing, input.fromDate(), input.toDate())) {
                    return Result.updateFailure("This company already has a sponsorship during this period");
                }
            }
            
            // Update the sponsorship
            SponsorshipRecord updatedSponsorship = new SponsorshipRecord(
                input.sponsorshipId(),
                input.companyId(),
                input.fromDate(),
                input.toDate(),
                input.sponsorshipLevel(),
                input.notes(),
                sponsorshipOpt.get().createdAt(),
                java.time.LocalDateTime.now()
            );
            
            SponsorshipRecord savedSponsorship = sponsorshipApplicationService.saveSponsorship(updatedSponsorship);
            
            return Result.updateSuccess(savedSponsorship);
        } catch (Exception e) {
            return Result.updateFailure("Failed to update sponsorship: " + e.getMessage());
        }
    }
    
    private boolean datesOverlap(SponsorshipRecord existing, java.time.LocalDate newFromDate, java.time.LocalDate newToDate) {
        // If either sponsorship is open-ended (no end date), check if start dates could overlap
        if (existing.toDate() == null || newToDate == null) {
            // If existing has no end date, new start must be after existing start to not overlap
            if (existing.toDate() == null && newFromDate != null) {
                return !newFromDate.isAfter(existing.fromDate());
            }
            // If new has no end date, existing must end before new starts to not overlap
            if (newToDate == null && existing.toDate() != null) {
                return !existing.toDate().isBefore(newFromDate);
            }
            // Both are open-ended
            if (existing.toDate() == null && newToDate == null) {
                return true; // Always overlap
            }
        }
        
        // Both have end dates, check for overlap
        if (existing.fromDate() != null && existing.toDate() != null && 
            newFromDate != null && newToDate != null) {
            return !(newToDate.isBefore(existing.fromDate()) || newFromDate.isAfter(existing.toDate()));
        }
        
        return false;
    }
}