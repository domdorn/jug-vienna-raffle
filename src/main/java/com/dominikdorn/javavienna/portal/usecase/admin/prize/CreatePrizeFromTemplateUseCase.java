package com.dominikdorn.javavienna.portal.usecase.admin.prize;

import com.dominikdorn.javavienna.portal.domain.model.PrizeRecord;

public interface CreatePrizeFromTemplateUseCase {
    
    record Input(Long templateId, Long eventId, String voucherCode) {}
    
    record Result(boolean success, PrizeRecord createdPrize, String errorMessage) {
        public static Result success(PrizeRecord createdPrize) {
            return new Result(true, createdPrize, null);
        }
        
        public static Result failure(String errorMessage) {
            return new Result(false, null, errorMessage);
        }
    }
    
    Result execute(Input input);
}