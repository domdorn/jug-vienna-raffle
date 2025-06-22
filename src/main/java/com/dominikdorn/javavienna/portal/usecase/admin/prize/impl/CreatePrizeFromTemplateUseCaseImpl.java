package com.dominikdorn.javavienna.portal.usecase.admin.prize.impl;

import com.dominikdorn.javavienna.portal.domain.model.PrizeRecord;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.port.out.PrizePort;
import com.dominikdorn.javavienna.portal.usecase.admin.prize.CreatePrizeFromTemplateUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CreatePrizeFromTemplateUseCaseImpl implements CreatePrizeFromTemplateUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(CreatePrizeFromTemplateUseCaseImpl.class);
    
    private final PrizePort prizePort;
    private final EventDraftPort eventDraftPort;
    
    @Override
    public Result execute(Input input) {
        try {
            // Validate input
            if (input.templateId() == null) {
                return Result.failure("Template ID is required");
            }
            
            if (input.eventId() == null) {
                return Result.failure("Event ID is required");
            }
            
            // Check if event exists
            var event = eventDraftPort.findById(input.eventId());
            if (event.isEmpty()) {
                return Result.failure("Event not found with ID: " + input.eventId());
            }
            
            // Create prize from template
            PrizeRecord createdPrize = prizePort.createPrizeFromTemplateForEvent(
                input.templateId(),
                input.eventId(),
                input.voucherCode()
            );
            
            logger.info("Created prize '{}' from template {} for event: {}", 
                createdPrize.name(), input.templateId(), input.eventId());
            
            return Result.success(createdPrize);
            
        } catch (Exception e) {
            logger.error("Error creating prize from template {} for event: {}", 
                input.templateId(), input.eventId(), e);
            return Result.failure("Failed to create prize from template: " + e.getMessage());
        }
    }
}