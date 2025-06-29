package com.dominikdorn.javavienna.portal.usecase.event;

import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import java.util.List;

/**
 * Use case for retrieving event participants with their avatar information
 * for display on the event detail page.
 */
public interface GetEventParticipantsWithAvatarsUseCase {
    
    record Input(Long eventId, boolean onlyWithPhotos) {}
    
    record ParticipantAvatar(
        Long memberId,
        String name,
        String photoUrl,
        boolean isOrganizer,
        boolean hasAttended
    ) {}
    
    record Result(
        boolean success,
        List<ParticipantAvatar> participants,
        int totalCount,
        int withPhotosCount,
        String errorMessage
    ) {
        public static Result success(List<ParticipantAvatar> participants, int totalCount, int withPhotosCount) {
            return new Result(true, participants, totalCount, withPhotosCount, null);
        }
        
        public static Result failure(String errorMessage) {
            return new Result(false, List.of(), 0, 0, errorMessage);
        }
    }
    
    Result execute(Input input);
}