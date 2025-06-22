package com.dominikdorn.javavienna.portal.usecase.admin.prize.impl;

import com.dominikdorn.javavienna.portal.domain.model.PrizeTemplateRecord;
import com.dominikdorn.javavienna.portal.port.out.PrizePort;
import com.dominikdorn.javavienna.portal.usecase.admin.prize.SavePrizeTemplateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class SavePrizeTemplateUseCaseImpl implements SavePrizeTemplateUseCase {
    
    private final PrizePort prizePort;
    
    @Override
    public Result execute(Input input) {
        try {
            if (input.prizeTemplate() == null) {
                return Result.createFailure("Prize template is required");
            }
            
            PrizeTemplateRecord template = input.prizeTemplate();
            
            // Validate required fields
            if (template.name() == null || template.name().isBlank()) {
                return Result.createFailure("Template name is required");
            }
            
            // Save the template
            PrizeTemplateRecord savedTemplate = prizePort.savePrizeTemplateRecord(template);
            
            return Result.createSuccess(savedTemplate);
        } catch (Exception e) {
            return Result.createFailure("Failed to save prize template: " + e.getMessage());
        }
    }
}