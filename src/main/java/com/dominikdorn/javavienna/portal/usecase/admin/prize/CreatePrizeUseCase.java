package com.dominikdorn.javavienna.portal.usecase.admin.prize;

import com.dominikdorn.javavienna.portal.domain.model.PrizeRecord;
import java.time.LocalDate;

/**
 * Use case for creating a new prize.
 */
public interface CreatePrizeUseCase {
    
    /**
     * Executes the use case to create a new prize.
     * 
     * @param input The input containing prize details
     * @return The result of the creation attempt
     */
    Result execute(Input input);
    
    /**
     * Input record for creating a prize.
     * 
     * @param eventId The ID of the event the prize belongs to
     * @param name The name of the prize
     * @param description The description of the prize
     * @param voucherCode Optional voucher code for the prize
     * @param validUntil Optional expiration date for the prize
     * @param fromTemplateId Optional template ID if creating from template
     */
    record Input(
        Long eventId,
        String name,
        String description,
        String voucherCode,
        LocalDate validUntil,
        Long fromTemplateId
    ) {}
    
    /**
     * Result of the create prize operation.
     * 
     * @param success Whether the operation was successful
     * @param prize The created prize if successful
     * @param errorMessage Error message if the operation failed
     */
    record Result(
        boolean success,
        PrizeRecord prize,
        String errorMessage
    ) {
        /**
         * Create a successful result
         */
        public static Result createSuccess(PrizeRecord prize) {
            return new Result(true, prize, null);
        }
        
        /**
         * Create a failure result
         */
        public static Result createFailure(String errorMessage) {
            return new Result(false, null, errorMessage);
        }
    }
}