package com.dominikdorn.javavienna.portal.usecase.admin.sponsorship;

import com.dominikdorn.javavienna.portal.domain.model.SponsorshipRecord;

import java.time.LocalDate;

/**
 * Use case for creating a new sponsorship.
 */
public interface CreateSponsorshipUseCase {
    
    /**
     * Executes the use case to create a new sponsorship.
     * 
     * @param input The input containing sponsorship details
     * @return The result of the creation attempt
     */
    Result execute(Input input);
    
    /**
     * Input record for creating a sponsorship.
     * 
     * @param companyId The ID of the sponsoring company
     * @param fromDate The start date of the sponsorship
     * @param toDate The end date of the sponsorship (optional, null for ongoing)
     * @param sponsorshipLevel The level/type of sponsorship
     * @param notes Optional notes about the sponsorship
     */
    record Input(
        Long companyId,
        LocalDate fromDate,
        LocalDate toDate,
        String sponsorshipLevel,
        String notes
    ) {}
    
    /**
     * Result of the create sponsorship operation.
     * 
     * @param success Whether the operation was successful
     * @param sponsorship The created sponsorship if successful
     * @param errorMessage Error message if the operation failed
     */
    record Result(
        boolean success,
        SponsorshipRecord sponsorship,
        String errorMessage
    ) {
        /**
         * Create a successful result
         */
        public static Result createSuccess(SponsorshipRecord sponsorship) {
            return new Result(true, sponsorship, null);
        }
        
        /**
         * Create a failure result
         */
        public static Result createFailure(String errorMessage) {
            return new Result(false, null, errorMessage);
        }
    }
}