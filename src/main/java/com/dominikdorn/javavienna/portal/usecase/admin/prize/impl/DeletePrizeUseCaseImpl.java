package com.dominikdorn.javavienna.portal.usecase.admin.prize.impl;

import com.dominikdorn.javavienna.portal.port.out.PrizePort;
import com.dominikdorn.javavienna.portal.usecase.admin.prize.DeletePrizeUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class DeletePrizeUseCaseImpl implements DeletePrizeUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(DeletePrizeUseCaseImpl.class);
    
    private final PrizePort prizePort;
    
    @Override
    public Result execute(Long prizeId) {
        try {
            if (prizeId == null) {
                return Result.createFailure("Prize ID is required");
            }
            
            // Check if prize exists
            var prize = prizePort.getPrizeById(prizeId);
            if (prize.isEmpty()) {
                return Result.createFailure("Prize not found with ID: " + prizeId);
            }
            
            // Don't allow deleting won prizes
            if (prize.get().winner() != null) {
                return Result.createFailure("Cannot delete a prize that has already been won");
            }
            
            // Delete the prize
            prizePort.deletePrize(prizeId);
            
            logger.info("Deleted prize '{}' with ID: {}", prize.get().name(), prizeId);
            
            return Result.createSuccess();
            
        } catch (Exception e) {
            logger.error("Error deleting prize with ID: {}", prizeId, e);
            return Result.createFailure("Failed to delete prize: " + e.getMessage());
        }
    }
}