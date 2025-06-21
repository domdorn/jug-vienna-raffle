package com.dominikdorn.javavienna.portal.usecase.admin.sponsorship;

import com.dominikdorn.javavienna.portal.domain.model.SponsorshipRecord;

import java.time.LocalDate;

/**
 * Use case for updating an existing sponsorship.
 */
public interface UpdateSponsorshipUseCase {
    
    /**
     * Executes the use case to update an existing sponsorship.
     * 
     * @param input The input containing updated sponsorship details
     * @return The result of the update attempt
     */
    Result execute(Input input);
    
    /**
     * Input record for updating a sponsorship.
     * 
     * @param sponsorshipId The ID of the sponsorship to update
     * @param companyId The ID of the sponsoring company
     * @param fromDate The start date of the sponsorship
     * @param toDate The end date of the sponsorship (optional, null for ongoing)
     * @param sponsorshipLevel The level/type of sponsorship
     * @param notes Optional notes about the sponsorship
     */
    record Input(
        Long sponsorshipId,
        Long companyId,
        LocalDate fromDate,
        LocalDate toDate,
        String sponsorshipLevel,
        String notes
    ) {}
    
    /**
     * Result of the update sponsorship operation.
     * 
     * @param success Whether the operation was successful
     * @param sponsorship The updated sponsorship if successful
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
        public static Result updateSuccess(SponsorshipRecord sponsorship) {
            return new Result(true, sponsorship, null);
        }
        
        /**
         * Create a failure result
         */
        public static Result updateFailure(String errorMessage) {
            return new Result(false, null, errorMessage);
        }
    }
}