package com.dominikdorn.javavienna.portal.usecase.admin.prize.impl;

import com.dominikdorn.javavienna.portal.port.out.PrizePort;
import com.dominikdorn.javavienna.portal.usecase.admin.prize.DeletePrizeTemplateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class DeletePrizeTemplateUseCaseImpl implements DeletePrizeTemplateUseCase {
    
    private final PrizePort prizePort;
    
    @Override
    public Result execute(Input input) {
        try {
            if (input.prizeTemplateId() == null) {
                return Result.createFailure("Prize template ID is required");
            }
            
            // Check if template exists
            var templateOpt = prizePort.getPrizeTemplateRecordById(input.prizeTemplateId());
            if (templateOpt.isEmpty()) {
                return Result.createFailure("Prize template not found");
            }
            
            // Delete the template
            prizePort.deletePrizeTemplate(input.prizeTemplateId());
            
            return Result.createSuccess();
        } catch (Exception e) {
            return Result.createFailure("Failed to delete prize template: " + e.getMessage());
        }
    }
}