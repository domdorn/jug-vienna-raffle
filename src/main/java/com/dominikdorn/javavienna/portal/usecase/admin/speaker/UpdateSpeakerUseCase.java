package com.dominikdorn.javavienna.portal.usecase.admin.speaker;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.usecase.UseCase;
import java.util.UUID;

/**
 * Use case for updating an existing speaker.
 */
public interface UpdateSpeakerUseCase extends UseCase<UpdateSpeakerUseCase.Input, UpdateSpeakerUseCase.Result> {
    
    record Input(
        Long id,
        String name,
        String bio,
        String profilePicUrl,
        UUID profileImageUuid,
        String linkedinUrl,
        String twitterHandle,
        String githubHandle,
        String websiteUrl,
        boolean active
    ) {}
    
    record Result(
        boolean success,
        SpeakerRecord speaker,
        String errorMessage
    ) {
        public static Result createSuccess(SpeakerRecord speaker) {
            return new Result(true, speaker, null);
        }
        
        public static Result createFailure(String errorMessage) {
            return new Result(false, null, errorMessage);
        }
    }
}