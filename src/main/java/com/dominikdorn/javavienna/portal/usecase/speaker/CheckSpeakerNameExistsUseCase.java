package com.dominikdorn.javavienna.portal.usecase.speaker;

public interface CheckSpeakerNameExistsUseCase {
    
    boolean execute(Input input);
    
    record Input(
        String name,
        Long excludeId
    ) {}
}