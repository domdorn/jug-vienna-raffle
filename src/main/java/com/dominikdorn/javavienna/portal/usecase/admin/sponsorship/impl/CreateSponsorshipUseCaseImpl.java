package com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.impl;

import com.dominikdorn.javavienna.portal.domain.model.SponsorshipRecord;
import com.dominikdorn.javavienna.portal.port.out.CompanyPort;
import com.dominikdorn.javavienna.portal.port.out.SponsorshipPort;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.CreateSponsorshipUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateSponsorshipUseCaseImpl implements CreateSponsorshipUseCase {
    
    private final SponsorshipPort sponsorshipPort;
    private final CompanyPort companyPort;
    
    @Override
    public Result execute(Input input) {
        try {
            // Validate input
            if (input.companyId() == null) {
                return Result.createFailure("Company ID is required");
            }
            
            if (input.sponsorshipLevel() == null || input.sponsorshipLevel().isBlank()) {
                return Result.createFailure("Sponsorship level is required");
            }
            
            // Validate company exists
            var companyOpt = companyPort.findById(input.companyId());
            if (companyOpt.isEmpty()) {
                return Result.createFailure("Company not found");
            }
            
            // Validate date logic
            if (input.toDate() != null && input.fromDate() != null && 
                input.toDate().isBefore(input.fromDate())) {
                return Result.createFailure("End date cannot be before start date");
            }
            
            // Check for overlapping sponsorships
            var existingSponsorships = sponsorshipPort.findByCompanyId(input.companyId());
            for (SponsorshipRecord existing : existingSponsorships) {
                if (datesOverlap(existing, input.fromDate(), input.toDate())) {
                    return Result.createFailure("This company already has a sponsorship during this period");
                }
            }
            
            // Create the new sponsorship
            SponsorshipRecord newSponsorship = SponsorshipRecord.createNew(
                input.companyId(),
                input.fromDate(),
                input.toDate(),
                input.sponsorshipLevel(),
                input.notes()
            );
            
            SponsorshipRecord savedSponsorship = sponsorshipPort.save(newSponsorship);
            
            return Result.createSuccess(savedSponsorship);
        } catch (Exception e) {
            return Result.createFailure("Failed to create sponsorship: " + e.getMessage());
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