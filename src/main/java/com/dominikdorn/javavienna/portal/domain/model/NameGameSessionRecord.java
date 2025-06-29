package com.dominikdorn.javavienna.portal.domain.model;

import java.time.OffsetDateTime;

/**
 * Domain model for individual game sessions of the name learning game.
 */
public record NameGameSessionRecord(
    Long id,
    String userId,
    Long eventId,
    int pointsEarned,
    int correctAnswers,
    int totalQuestions,
    int currentStreak,
    int highestStreak,
    boolean gameCompleted,
    OffsetDateTime startedAt,
    OffsetDateTime completedAt
) {
    /**
     * Create a new game session.
     */
    public static NameGameSessionRecord createNew(String userId, Long eventId) {
        return new NameGameSessionRecord(
            null,
            userId,
            eventId,
            0,
            0,
            0,
            0,
            0,
            false,
            OffsetDateTime.now(),
            null
        );
    }
    
    /**
     * Update session with question result.
     */
    public NameGameSessionRecord recordAnswer(boolean correct, int points) {
        return new NameGameSessionRecord(
            this.id,
            this.userId,
            this.eventId,
            this.pointsEarned + (correct ? points : 0),
            correct ? this.correctAnswers + 1 : this.correctAnswers,
            this.totalQuestions + 1,
            correct ? this.currentStreak + 1 : 0,
            correct ? Math.max(this.highestStreak, this.currentStreak + 1) : this.highestStreak,
            this.gameCompleted,
            this.startedAt,
            this.completedAt
        );
    }
    
    /**
     * Mark the game as completed.
     */
    public NameGameSessionRecord complete() {
        return new NameGameSessionRecord(
            this.id,
            this.userId,
            this.eventId,
            this.pointsEarned,
            this.correctAnswers,
            this.totalQuestions,
            this.currentStreak,
            this.highestStreak,
            true,
            this.startedAt,
            OffsetDateTime.now()
        );
    }
    
    /**
     * Check if this was a perfect game (all answers correct).
     */
    public boolean isPerfectGame() {
        return gameCompleted && correctAnswers == totalQuestions && totalQuestions > 0;
    }
}