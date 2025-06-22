package com.dominikdorn.javavienna.portal.usecase.admin.prize;

import com.dominikdorn.javavienna.portal.domain.model.PrizeFormRecord;

public interface SavePrizeFormUseCase {
    
    record Input(PrizeFormRecord prizeForm, Long eventId) {}
    
    record Result(boolean success, PrizeFormRecord savedPrize, String errorMessage) {
        public static Result success(PrizeFormRecord savedPrize) {
            return new Result(true, savedPrize, null);
        }
        
        public static Result failure(String errorMessage) {
            return new Result(false, null, errorMessage);
        }
    }
    
    Result execute(Input input);
}