-- V8: Update prize table with all required columns

-- First drop the table if it exists from V7 migration
DROP TABLE IF EXISTS prize CASCADE;

-- Create prizes table with all columns from Prize entity
CREATE TABLE prize (
    id BIGINT NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    event_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    winner_name VARCHAR(255),
    description VARCHAR(2000),
    voucher_code VARCHAR(255),
    valid_until DATE,
    template_text VARCHAR(4000),
    winner_id BIGINT,
    sponsor VARCHAR(255),
    winner_participant_id BIGINT,
    position INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_prize_event FOREIGN KEY (event_id) REFERENCES event(id),
    CONSTRAINT fk_prize_winner FOREIGN KEY (winner_id) REFERENCES participant(id),
    CONSTRAINT fk_prize_winner_participant FOREIGN KEY (winner_participant_id) REFERENCES participant(id)
);

-- Create sequence if it doesn't exist
CREATE SEQUENCE IF NOT EXISTS prize_seq START WITH 1 INCREMENT BY 50;

-- Create indexes for performance
CREATE INDEX idx_prize_event_id ON prize(event_id);
CREATE INDEX idx_prize_winner_id ON prize(winner_id);