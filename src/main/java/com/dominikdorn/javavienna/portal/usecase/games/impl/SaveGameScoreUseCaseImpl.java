package com.dominikdorn.javavienna.portal.usecase.games.impl;

import com.dominikdorn.javavienna.portal.domain.model.NameGameScoreRecord;
import com.dominikdorn.javavienna.portal.domain.model.NameGameSessionRecord;
import com.dominikdorn.javavienna.portal.port.out.NameGamePort;
import com.dominikdorn.javavienna.portal.usecase.games.SaveGameScoreUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class SaveGameScoreUseCaseImpl implements SaveGameScoreUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(SaveGameScoreUseCaseImpl.class);
    
    private final NameGamePort nameGamePort;
    
    @Override
    public Result execute(Input input) {
        try {
            // Create game session record
            NameGameSessionRecord session = NameGameSessionRecord.createNew(input.userId(), input.eventId());
            
            // Update session with game results
            for (int i = 0; i < input.correctAnswers(); i++) {
                session = session.recordAnswer(true, 0); // Points will be calculated separately
            }
            for (int i = 0; i < (input.totalQuestions() - input.correctAnswers()); i++) {
                session = session.recordAnswer(false, 0);
            }
            
            // Update with actual points and streak
            session = new NameGameSessionRecord(
                session.id(),
                session.userId(),
                session.eventId(),
                input.pointsEarned(),
                session.correctAnswers(),
                session.totalQuestions(),
                input.highestStreak(),
                input.highestStreak(),
                session.gameCompleted(),
                session.startedAt(),
                session.completedAt()
            );
            
            // Mark as completed
            session = session.complete();
            
            // Save the session
            NameGameSessionRecord savedSession = nameGamePort.saveGameSession(session);
            
            // Get or create player score record
            NameGameScoreRecord score = nameGamePort.findScoreByUserId(input.userId())
                .orElseGet(() -> NameGameScoreRecord.createNew(input.userId(), input.userName()));
            
            // Update score with game results
            score = score.updateWithGameResult(
                input.pointsEarned(), 
                input.perfectGame(), 
                input.highestStreak()
            );
            
            // Save updated score
            NameGameScoreRecord savedScore = nameGamePort.saveGameScore(score);
            
            // Get player's new rank
            int newRank = nameGamePort.getPlayerRank(input.userId());
            
            logger.info("Saved game score for user {} - Points: {}, New Total: {}, Rank: {}", 
                       input.userId(), input.pointsEarned(), savedScore.totalPoints(), newRank);
            
            return Result.success(savedSession.id(), savedScore.totalPoints(), newRank);
            
        } catch (Exception e) {
            logger.error("Error saving game score for user {}", input.userId(), e);
            return Result.failure("Failed to save game score: " + e.getMessage());
        }
    }
}