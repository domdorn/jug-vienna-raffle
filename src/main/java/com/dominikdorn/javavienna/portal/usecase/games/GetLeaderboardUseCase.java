package com.dominikdorn.javavienna.portal.usecase.games;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Use case for retrieving the leaderboard for the name learning game.
 */
public interface GetLeaderboardUseCase {
    
    enum TimeFrame {
        ALL_TIME,
        WEEKLY,
        DAILY
    }
    
    record Input(
        Long eventId,
        TimeFrame timeFrame,
        int limit
    ) {}
    
    record LeaderboardEntry(
        int rank,
        String userId,
        String userName,
        int totalPoints,
        int gamesPlayed,
        int perfectGames,
        int highestStreak,
        LocalDateTime lastPlayed,
        boolean isCurrentUser
    ) {}
    
    record Result(
        boolean success,
        List<LeaderboardEntry> entries,
        int totalPlayers,
        String errorMessage
    ) {
        public static Result success(List<LeaderboardEntry> entries, int totalPlayers) {
            return new Result(true, entries, totalPlayers, null);
        }
        
        public static Result failure(String errorMessage) {
            return new Result(false, List.of(), 0, errorMessage);
        }
    }
    
    Result execute(Input input);
}