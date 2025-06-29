package com.dominikdorn.javavienna.portal.port.out;

import com.dominikdorn.javavienna.portal.domain.model.NameGameScoreRecord;
import com.dominikdorn.javavienna.portal.domain.model.NameGameSessionRecord;

import java.util.List;
import java.util.Optional;

/**
 * Port for name learning game operations.
 */
public interface NameGamePort {
    
    /**
     * Save a game session.
     */
    NameGameSessionRecord saveGameSession(NameGameSessionRecord session);
    
    /**
     * Find a player's score record by user ID.
     */
    Optional<NameGameScoreRecord> findScoreByUserId(String userId);
    
    /**
     * Save or update a player's score.
     */
    NameGameScoreRecord saveGameScore(NameGameScoreRecord score);
    
    /**
     * Get a player's current rank.
     */
    int getPlayerRank(String userId);
    
    /**
     * Get top scores of all time.
     */
    List<NameGameScoreRecord> getTopScores(int limit);
    
    /**
     * Get top scores for the current week.
     */
    List<NameGameScoreRecord> getTopScoresForWeek(int limit);
    
    /**
     * Get top scores for today.
     */
    List<NameGameScoreRecord> getTopScoresForDay(int limit);
    
    /**
     * Get total number of players who have played the game.
     */
    int getTotalPlayers();
    
    /**
     * Get game sessions for a specific event.
     */
    List<NameGameSessionRecord> getSessionsForEvent(Long eventId);
    
    /**
     * Get recent game sessions for a user.
     */
    List<NameGameSessionRecord> getRecentSessionsForUser(String userId, int limit);
}