package com.dominikdorn.javavienna.portal.usecase.admin.prize.impl;

import com.dominikdorn.javavienna.portal.domain.model.PrizeRecord;
import com.dominikdorn.javavienna.portal.domain.model.PrizeTemplateRecord;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.port.out.PrizePort;
import com.dominikdorn.javavienna.portal.usecase.admin.prize.CreatePrizeUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Transactional
public class CreatePrizeUseCaseImpl implements CreatePrizeUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(CreatePrizeUseCaseImpl.class);
    
    private final PrizePort prizePort;
    private final EventDraftPort eventDraftPort;
    
    @Override
    public Result execute(Input input) {
        try {
            // Validate input
            if (input.eventId() == null) {
                return Result.createFailure("Event ID is required");
            }
            
            if (input.name() == null || input.name().trim().isEmpty()) {
                return Result.createFailure("Prize name is required");
            }
            
            // Check if event exists
            var event = eventDraftPort.findById(input.eventId());
            if (event.isEmpty()) {
                return Result.createFailure("Event not found with ID: " + input.eventId());
            }
            
            PrizeRecord newPrize;
            
            if (input.fromTemplateId() != null) {
                // Create from template
                newPrize = prizePort.createPrizeFromTemplateForEvent(
                    input.fromTemplateId(),
                    input.eventId(),
                    input.voucherCode()
                );
                
                // Override template values if provided
                if ((input.name() != null && !input.name().isBlank()) || 
                    input.description() != null || 
                    input.validUntil() != null) {
                    // Create a new prize with overridden values
                    newPrize = new PrizeRecord(
                        newPrize.id(),
                        input.name() != null && !input.name().isBlank() ? input.name() : newPrize.name(),
                        input.description() != null ? input.description() : newPrize.description(),
                        newPrize.templateText(),
                        newPrize.winner(),
                        newPrize.eventId(),
                        input.voucherCode() != null ? input.voucherCode() : newPrize.voucherCode(),
                        input.validUntil() != null ? input.validUntil() : newPrize.validUntil()
                    );
                }
            } else {
                // Create new prize from scratch
                newPrize = new PrizeRecord(
                    null, // ID will be generated
                    input.name().trim(),
                    input.description(),
                    null, // templateText
                    null, // No winner yet
                    input.eventId(),
                    input.voucherCode(),
                    input.validUntil()
                );
            }
            
            // Save the prize
            PrizeRecord savedPrize = prizePort.savePrize(newPrize);
            
            logger.info("Created prize '{}' with ID: {} for event: {}", 
                savedPrize.name(), savedPrize.id(), input.eventId());
            
            return Result.createSuccess(savedPrize);
            
        } catch (Exception e) {
            logger.error("Error creating prize for event: {}", input.eventId(), e);
            return Result.createFailure("Failed to create prize: " + e.getMessage());
        }
    }
}