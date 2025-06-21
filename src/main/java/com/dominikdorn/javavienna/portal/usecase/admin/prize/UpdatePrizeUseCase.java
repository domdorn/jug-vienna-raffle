package com.dominikdorn.javavienna.portal.usecase.admin.prize;

import com.dominikdorn.javavienna.portal.domain.model.PrizeRecord;
import java.time.LocalDate;

/**
 * Use case for updating an existing prize.
 */
public interface UpdatePrizeUseCase {
    
    /**
     * Executes the use case to update a prize.
     * 
     * @param input The input containing updated prize details
     * @return The result of the update attempt
     */
    Result execute(Input input);
    
    /**
     * Input record for updating a prize.
     * 
     * @param id The ID of the prize to update
     * @param name The updated name of the prize
     * @param description The updated description of the prize
     * @param voucherCode Updated voucher code for the prize
     * @param validUntil Updated expiration date for the prize
     */
    record Input(
        Long id,
        String name,
        String description,
        String voucherCode,
        LocalDate validUntil
    ) {}
    
    /**
     * Result of the update prize operation.
     * 
     * @param success Whether the operation was successful
     * @param prize The updated prize if successful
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