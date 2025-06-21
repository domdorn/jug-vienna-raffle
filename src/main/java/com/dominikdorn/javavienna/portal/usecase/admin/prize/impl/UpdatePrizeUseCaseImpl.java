package com.dominikdorn.javavienna.portal.usecase.admin.prize.impl;

import com.dominikdorn.javavienna.portal.domain.model.PrizeRecord;
import com.dominikdorn.javavienna.portal.port.out.PrizePort;
import com.dominikdorn.javavienna.portal.usecase.admin.prize.UpdatePrizeUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdatePrizeUseCaseImpl implements UpdatePrizeUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(UpdatePrizeUseCaseImpl.class);
    
    private final PrizePort prizePort;
    
    @Override
    public Result execute(Input input) {
        try {
            // Validate input
            if (input.id() == null) {
                return Result.createFailure("Prize ID is required");
            }
            
            if (input.name() == null || input.name().trim().isEmpty()) {
                return Result.createFailure("Prize name is required");
            }
            
            // Check if prize exists
            var existingPrize = prizePort.getPrizeById(input.id());
            if (existingPrize.isEmpty()) {
                return Result.createFailure("Prize not found with ID: " + input.id());
            }
            
            var prize = existingPrize.get();
            
            // Don't allow updating won prizes (except maybe voucher code)
            if (prize.winner() != null) {
                // Only allow updating voucher code for won prizes
                if (!input.name().equals(prize.name()) || 
                    !equalsOrBothNull(input.description(), prize.description()) ||
                    !equalsOrBothNull(input.validUntil(), prize.validUntil())) {
                    return Result.createFailure("Cannot update prize that has already been won (except voucher code)");
                }
            }
            
            // Create updated prize record
            PrizeRecord updatedPrize = new PrizeRecord(
                prize.id(),
                input.name().trim(),
                input.description(),
                prize.templateText(), // Keep original template text
                prize.winner(),
                prize.eventId(),
                input.voucherCode(),
                input.validUntil()
            );
            
            // Save the updated prize
            PrizeRecord savedPrize = prizePort.savePrize(updatedPrize);
            
            logger.info("Updated prize '{}' with ID: {}", savedPrize.name(), savedPrize.id());
            
            return Result.createSuccess(savedPrize);
            
        } catch (Exception e) {
            logger.error("Error updating prize with ID: {}", input.id(), e);
            return Result.createFailure("Failed to update prize: " + e.getMessage());
        }
    }
    
    private boolean equalsOrBothNull(Object a, Object b) {
        if (a == null && b == null) {
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        return a.equals(b);
    }
}