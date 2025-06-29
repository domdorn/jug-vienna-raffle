package com.dominikdorn.javavienna.portal.usecase.games.impl;

import com.dominikdorn.javavienna.portal.domain.model.NameGameScoreRecord;
import com.dominikdorn.javavienna.portal.port.out.NameGamePort;
import com.dominikdorn.javavienna.portal.usecase.games.GetLeaderboardUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetLeaderboardUseCaseImpl implements GetLeaderboardUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(GetLeaderboardUseCaseImpl.class);
    
    private final NameGamePort nameGamePort;
    
    @Override
    public Result execute(Input input) {
        try {
            // Get current user ID
            String currentUserId = getCurrentUserId();
            
            // Get leaderboard data based on time frame
            List<NameGameScoreRecord> scores = switch (input.timeFrame()) {
                case ALL_TIME -> nameGamePort.getTopScores(input.limit());
                case WEEKLY -> nameGamePort.getTopScoresForWeek(input.limit());
                case DAILY -> nameGamePort.getTopScoresForDay(input.limit());
            };
            
            // Convert to leaderboard entries
            AtomicInteger rank = new AtomicInteger(1);
            List<LeaderboardEntry> entries = scores.stream()
                .map(score -> new LeaderboardEntry(
                    rank.getAndIncrement(),
                    score.userId(),
                    score.userName(),
                    score.totalPoints(),
                    score.gamesPlayed(),
                    score.perfectGames(),
                    score.highestStreak(),
                    LocalDateTime.ofInstant(score.lastPlayed().toInstant(), ZoneId.systemDefault()),
                    score.userId().equals(currentUserId)
                ))
                .collect(Collectors.toList());
            
            // Get total player count
            int totalPlayers = nameGamePort.getTotalPlayers();
            
            logger.info("Retrieved leaderboard with {} entries for timeframe {}", 
                       entries.size(), input.timeFrame());
            
            return Result.success(entries, totalPlayers);
            
        } catch (Exception e) {
            logger.error("Error retrieving leaderboard", e);
            return Result.failure("Failed to retrieve leaderboard: " + e.getMessage());
        }
    }
    
    private String getCurrentUserId() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return null;
    }
}