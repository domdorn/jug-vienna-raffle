package com.dominikdorn.javavienna.portal.usecase.admin.prize;

import com.dominikdorn.javavienna.portal.domain.model.PrizeTemplateRecord;

public interface SavePrizeTemplateUseCase {
    
    Result execute(Input input);
    
    record Input(
        PrizeTemplateRecord prizeTemplate
    ) {}
    
    record Result(
        boolean success,
        String errorMessage,
        PrizeTemplateRecord savedTemplate
    ) {
        public static Result createSuccess(PrizeTemplateRecord savedTemplate) {
            return new Result(true, null, savedTemplate);
        }
        
        public static Result createFailure(String errorMessage) {
            return new Result(false, errorMessage, null);
        }
    }
}