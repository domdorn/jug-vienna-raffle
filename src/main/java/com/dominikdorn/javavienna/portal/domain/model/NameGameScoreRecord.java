package com.dominikdorn.javavienna.portal.domain.model;

import java.time.OffsetDateTime;

/**
 * Domain model for the name learning game score/leaderboard.
 */
public record NameGameScoreRecord(
    Long id,
    String userId,
    String userName,
    int totalPoints,
    int gamesPlayed,
    int perfectGames,
    int highestStreak,
    OffsetDateTime lastPlayed,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {
    /**
     * Create a new score record for a first-time player.
     */
    public static NameGameScoreRecord createNew(String userId, String userName) {
        OffsetDateTime now = OffsetDateTime.now();
        return new NameGameScoreRecord(
            null,
            userId,
            userName,
            0,
            0,
            0,
            0,
            now,
            now,
            now
        );
    }
    
    /**
     * Update the score with results from a completed game.
     */
    public NameGameScoreRecord updateWithGameResult(int pointsEarned, boolean perfectGame, int gameStreak) {
        return new NameGameScoreRecord(
            this.id,
            this.userId,
            this.userName,
            this.totalPoints + pointsEarned,
            this.gamesPlayed + 1,
            perfectGame ? this.perfectGames + 1 : this.perfectGames,
            Math.max(this.highestStreak, gameStreak),
            OffsetDateTime.now(),
            this.createdAt,
            OffsetDateTime.now()
        );
    }
}