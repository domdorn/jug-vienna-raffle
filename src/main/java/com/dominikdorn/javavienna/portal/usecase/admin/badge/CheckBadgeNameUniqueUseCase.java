package com.dominikdorn.javavienna.portal.usecase.admin.badge;

public interface CheckBadgeNameUniqueUseCase {
    
    boolean execute(Input input);
    
    record Input(
        String name,
        Long excludeId
    ) {}
}