package com.dominikdorn.javavienna.portal.usecase.admin.prize.impl;

import com.dominikdorn.javavienna.portal.domain.model.PrizeFormRecord;
import com.dominikdorn.javavienna.portal.domain.model.PrizeRecord;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.port.out.PrizePort;
import com.dominikdorn.javavienna.portal.usecase.admin.prize.SavePrizeFormUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class SavePrizeFormUseCaseImpl implements SavePrizeFormUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(SavePrizeFormUseCaseImpl.class);
    
    private final PrizePort prizePort;
    private final EventDraftPort eventDraftPort;
    
    @Override
    public Result execute(Input input) {
        try {
            // Validate input
            if (input.eventId() == null) {
                return Result.failure("Event ID is required");
            }
            
            if (input.prizeForm() == null) {
                return Result.failure("Prize form is required");
            }
            
            // Check if event exists
            var event = eventDraftPort.findById(input.eventId());
            if (event.isEmpty()) {
                return Result.failure("Event not found with ID: " + input.eventId());
            }
            
            // Convert form to domain record and save
            PrizeRecord prizeRecord = input.prizeForm().toPrizeRecord(input.eventId());
            PrizeRecord savedPrize = prizePort.savePrize(prizeRecord);
            
            // Convert back to form record for response
            PrizeFormRecord savedForm = PrizeFormRecord.fromPrizeRecord(savedPrize);
            
            logger.info("Saved prize '{}' with ID: {} for event: {}", 
                savedPrize.name(), savedPrize.id(), input.eventId());
            
            return Result.success(savedForm);
            
        } catch (Exception e) {
            logger.error("Error saving prize form for event: {}", input.eventId(), e);
            return Result.failure("Failed to save prize: " + e.getMessage());
        }
    }
}