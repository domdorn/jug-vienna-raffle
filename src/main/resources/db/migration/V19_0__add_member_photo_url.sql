-- Add photo URL to member table for storing participant avatars
ALTER TABLE member ADD COLUMN IF NOT EXISTS photo_url VARCHAR(500);

-- Create table for the name learning game scores
CREATE TABLE IF NOT EXISTS name_game_score (
    id BIGSERIAL PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL, -- Keycloak user ID
    user_name VARCHAR(255) NOT NULL, -- Display name
    total_points INTEGER NOT NULL DEFAULT 0,
    games_played INTEGER NOT NULL DEFAULT 0,
    perfect_games INTEGER NOT NULL DEFAULT 0,
    highest_streak INTEGER NOT NULL DEFAULT 0,
    last_played TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_name_game_score_user_id UNIQUE (user_id)
);

-- Create index for leaderboard queries
CREATE INDEX idx_name_game_score_total_points ON name_game_score(total_points DESC);
CREATE INDEX idx_name_game_score_last_played ON name_game_score(last_played DESC);

-- Create table for individual game sessions
CREATE TABLE IF NOT EXISTS name_game_session (
    id BIGSERIAL PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    event_id BIGINT NOT NULL REFERENCES event(id),
    points_earned INTEGER NOT NULL DEFAULT 0,
    correct_answers INTEGER NOT NULL DEFAULT 0,
    total_questions INTEGER NOT NULL DEFAULT 0,
    current_streak INTEGER NOT NULL DEFAULT 0,
    highest_streak INTEGER NOT NULL DEFAULT 0,
    game_completed BOOLEAN NOT NULL DEFAULT FALSE,
    started_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    completed_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT fk_name_game_session_event FOREIGN KEY (event_id) REFERENCES event(id)
);

-- Create index for session queries
CREATE INDEX idx_name_game_session_user_id ON name_game_session(user_id);
CREATE INDEX idx_name_game_session_event_id ON name_game_session(event_id);