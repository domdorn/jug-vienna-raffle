package com.dominikdorn.javavienna.portal.usecase.admin.badge;

public interface DeleteSpeakerBadgeUseCase {
    
    Result execute(Input input);
    
    record Input(
        Long badgeId
    ) {}
    
    record Result(
        boolean success,
        String errorMessage
    ) {
        public static Result createSuccess() {
            return new Result(true, null);
        }
        
        public static Result createFailure(String errorMessage) {
            return new Result(false, errorMessage);
        }
    }
}