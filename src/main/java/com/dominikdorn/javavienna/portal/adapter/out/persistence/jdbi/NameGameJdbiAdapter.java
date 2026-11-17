package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.mapper.RowMapper;
import org.jdbi.v3.core.statement.StatementContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.dominikdorn.javavienna.portal.domain.model.NameGameScoreRecord;
import com.dominikdorn.javavienna.portal.domain.model.NameGameSessionRecord;
import com.dominikdorn.javavienna.portal.port.out.NameGamePort;

@Component
public class NameGameJdbiAdapter implements NameGamePort {

  private static final Logger logger = LoggerFactory.getLogger(NameGameJdbiAdapter.class);

  private final Jdbi jdbi;

  public NameGameJdbiAdapter(Jdbi jdbi) {
    this.jdbi = jdbi;
  }

  // Row mapper for NameGameScoreRecord
  private static class NameGameScoreMapper implements RowMapper<NameGameScoreRecord> {
    @Override
    public NameGameScoreRecord map(ResultSet rs, StatementContext ctx) throws SQLException {
      return new NameGameScoreRecord(
          rs.getLong("id"),
          rs.getString("user_id"),
          rs.getString("user_name"),
          rs.getInt("total_points"),
          rs.getInt("games_played"),
          rs.getInt("perfect_games"),
          rs.getInt("highest_streak"),
          rs.getObject("last_played", OffsetDateTime.class),
          rs.getObject("created_at", OffsetDateTime.class),
          rs.getObject("updated_at", OffsetDateTime.class));
    }
  }

  // Row mapper for NameGameSessionRecord
  private static class NameGameSessionMapper implements RowMapper<NameGameSessionRecord> {
    @Override
    public NameGameSessionRecord map(ResultSet rs, StatementContext ctx) throws SQLException {
      return new NameGameSessionRecord(
          rs.getLong("id"),
          rs.getString("user_id"),
          rs.getLong("event_id"),
          rs.getInt("points_earned"),
          rs.getInt("correct_answers"),
          rs.getInt("total_questions"),
          rs.getInt("current_streak"),
          rs.getInt("highest_streak"),
          rs.getBoolean("game_completed"),
          rs.getObject("started_at", OffsetDateTime.class),
          rs.getObject("completed_at", OffsetDateTime.class));
    }
  }

  @Override
  public NameGameSessionRecord saveGameSession(NameGameSessionRecord session) {
    return jdbi.withHandle(
        handle -> {
          if (session.id() == null) {
            // Insert new session
            Long id =
                handle
                    .createUpdate(
                        """
                    INSERT INTO name_game_session (
                        user_id, event_id, points_earned, correct_answers,
                        total_questions, current_streak, highest_streak,
                        game_completed, started_at, completed_at
                    ) VALUES (
                        :userId, :eventId, :pointsEarned, :correctAnswers,
                        :totalQuestions, :currentStreak, :highestStreak,
                        :gameCompleted, :startedAt, :completedAt
                    )
                    """)
                    .bind("userId", session.userId())
                    .bind("eventId", session.eventId())
                    .bind("pointsEarned", session.pointsEarned())
                    .bind("correctAnswers", session.correctAnswers())
                    .bind("totalQuestions", session.totalQuestions())
                    .bind("currentStreak", session.currentStreak())
                    .bind("highestStreak", session.highestStreak())
                    .bind("gameCompleted", session.gameCompleted())
                    .bind("startedAt", session.startedAt())
                    .bind("completedAt", session.completedAt())
                    .executeAndReturnGeneratedKeys("id")
                    .mapTo(Long.class)
                    .one();

            return new NameGameSessionRecord(
                id,
                session.userId(),
                session.eventId(),
                session.pointsEarned(),
                session.correctAnswers(),
                session.totalQuestions(),
                session.currentStreak(),
                session.highestStreak(),
                session.gameCompleted(),
                session.startedAt(),
                session.completedAt());
          } else {
            // Update existing session
            handle
                .createUpdate(
                    """
                    UPDATE name_game_session SET
                        points_earned = :pointsEarned,
                        correct_answers = :correctAnswers,
                        total_questions = :totalQuestions,
                        current_streak = :currentStreak,
                        highest_streak = :highestStreak,
                        game_completed = :gameCompleted,
                        completed_at = :completedAt
                    WHERE id = :id
                    """)
                .bind("id", session.id())
                .bind("pointsEarned", session.pointsEarned())
                .bind("correctAnswers", session.correctAnswers())
                .bind("totalQuestions", session.totalQuestions())
                .bind("currentStreak", session.currentStreak())
                .bind("highestStreak", session.highestStreak())
                .bind("gameCompleted", session.gameCompleted())
                .bind("completedAt", session.completedAt())
                .execute();

            return session;
          }
        });
  }

  @Override
  public Optional<NameGameScoreRecord> findScoreByUserId(String userId) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery("SELECT * FROM name_game_score WHERE user_id = :userId")
                .bind("userId", userId)
                .map(new NameGameScoreMapper())
                .findOne());
  }

  @Override
  public NameGameScoreRecord saveGameScore(NameGameScoreRecord score) {
    return jdbi.withHandle(
        handle -> {
          if (score.id() == null) {
            // Insert new score
            Long id =
                handle
                    .createUpdate(
                        """
                    INSERT INTO name_game_score (
                        user_id, user_name, total_points, games_played,
                        perfect_games, highest_streak, last_played
                    ) VALUES (
                        :userId, :userName, :totalPoints, :gamesPlayed,
                        :perfectGames, :highestStreak, :lastPlayed
                    )
                    """)
                    .bind("userId", score.userId())
                    .bind("userName", score.userName())
                    .bind("totalPoints", score.totalPoints())
                    .bind("gamesPlayed", score.gamesPlayed())
                    .bind("perfectGames", score.perfectGames())
                    .bind("highestStreak", score.highestStreak())
                    .bind("lastPlayed", score.lastPlayed())
                    .executeAndReturnGeneratedKeys("id")
                    .mapTo(Long.class)
                    .one();

            return handle
                .createQuery("SELECT * FROM name_game_score WHERE id = :id")
                .bind("id", id)
                .map(new NameGameScoreMapper())
                .one();
          } else {
            // Update existing score
            handle
                .createUpdate(
                    """
                    UPDATE name_game_score SET
                        total_points = :totalPoints,
                        games_played = :gamesPlayed,
                        perfect_games = :perfectGames,
                        highest_streak = :highestStreak,
                        last_played = :lastPlayed
                    WHERE id = :id
                    """)
                .bind("id", score.id())
                .bind("totalPoints", score.totalPoints())
                .bind("gamesPlayed", score.gamesPlayed())
                .bind("perfectGames", score.perfectGames())
                .bind("highestStreak", score.highestStreak())
                .bind("lastPlayed", score.lastPlayed())
                .execute();

            return score;
          }
        });
  }

  @Override
  public int getPlayerRank(String userId) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT COUNT(*) + 1 as rank
                FROM name_game_score
                WHERE total_points > (
                    SELECT total_points FROM name_game_score WHERE user_id = :userId
                )
                """)
                .bind("userId", userId)
                .mapTo(Integer.class)
                .findOne()
                .orElse(0));
  }

  @Override
  public List<NameGameScoreRecord> getTopScores(int limit) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT * FROM name_game_score
                ORDER BY total_points DESC, games_played DESC, last_played DESC
                LIMIT :limit
                """)
                .bind("limit", limit)
                .map(new NameGameScoreMapper())
                .list());
  }

  @Override
  public List<NameGameScoreRecord> getTopScoresForWeek(int limit) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT * FROM name_game_score
                WHERE last_played >= NOW() - INTERVAL '7 days'
                ORDER BY total_points DESC, games_played DESC, last_played DESC
                LIMIT :limit
                """)
                .bind("limit", limit)
                .map(new NameGameScoreMapper())
                .list());
  }

  @Override
  public List<NameGameScoreRecord> getTopScoresForDay(int limit) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT * FROM name_game_score
                WHERE last_played >= NOW() - INTERVAL '1 day'
                ORDER BY total_points DESC, games_played DESC, last_played DESC
                LIMIT :limit
                """)
                .bind("limit", limit)
                .map(new NameGameScoreMapper())
                .list());
  }

  @Override
  public int getTotalPlayers() {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery("SELECT COUNT(DISTINCT user_id) FROM name_game_score")
                .mapTo(Integer.class)
                .one());
  }

  @Override
  public List<NameGameSessionRecord> getSessionsForEvent(Long eventId) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT * FROM name_game_session
                WHERE event_id = :eventId
                ORDER BY started_at DESC
                """)
                .bind("eventId", eventId)
                .map(new NameGameSessionMapper())
                .list());
  }

  @Override
  public List<NameGameSessionRecord> getRecentSessionsForUser(String userId, int limit) {
    return jdbi.withHandle(
        handle ->
            handle
                .createQuery(
                    """
                SELECT * FROM name_game_session
                WHERE user_id = :userId
                ORDER BY started_at DESC
                LIMIT :limit
                """)
                .bind("userId", userId)
                .bind("limit", limit)
                .map(new NameGameSessionMapper())
                .list());
  }
}
