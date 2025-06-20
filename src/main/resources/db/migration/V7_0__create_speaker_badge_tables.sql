-- Create speaker_badge table
CREATE TABLE speaker_badge (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    icon_url VARCHAR(500),
    version BIGINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create speaker_speaker_badge join table for many-to-many relationship
CREATE TABLE speaker_speaker_badge (
    speaker_id BIGINT NOT NULL,
    speaker_badge_id BIGINT NOT NULL,
    assigned_date DATE DEFAULT CURRENT_DATE,
    PRIMARY KEY (speaker_id, speaker_badge_id),
    CONSTRAINT fk_speaker_speaker_badge_speaker FOREIGN KEY (speaker_id) REFERENCES speaker(id) ON DELETE CASCADE,
    CONSTRAINT fk_speaker_speaker_badge_badge FOREIGN KEY (speaker_badge_id) REFERENCES speaker_badge(id) ON DELETE CASCADE
);

-- Create indexes
CREATE INDEX idx_speaker_speaker_badge_speaker_id ON speaker_speaker_badge(speaker_id);
CREATE INDEX idx_speaker_speaker_badge_badge_id ON speaker_speaker_badge(speaker_badge_id);

-- Insert initial badge values
INSERT INTO speaker_badge (name, description) VALUES
    ('Java Champion', 'Recognized for significant contributions to the Java community'),
    ('AWS Hero', 'Recognized as an AWS Hero for expertise and community contributions');