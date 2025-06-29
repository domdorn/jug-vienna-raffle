package com.dominikdorn.javavienna.portal.usecase.games;

import java.time.LocalDateTime;

/**
 * Use case for saving game scores and updating player statistics.
 */
public interface SaveGameScoreUseCase {
    
    record Input(
        String userId,
        String userName,
        Long eventId,
        int pointsEarned,
        int correctAnswers,
        int totalQuestions,
        int highestStreak,
        boolean perfectGame
    ) {}
    
    record Result(
        boolean success,
        Long sessionId,
        int newTotalPoints,
        int newRank,
        String errorMessage
    ) {
        public static Result success(Long sessionId, int newTotalPoints, int newRank) {
            return new Result(true, sessionId, newTotalPoints, newRank, null);
        }
        
        public static Result failure(String errorMessage) {
            return new Result(false, null, 0, 0, errorMessage);
        }
    }
    
    Result execute(Input input);
}