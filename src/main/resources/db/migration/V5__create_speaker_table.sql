-- Create speaker table for managing speakers globally
CREATE TABLE speaker (
    id BIGSERIAL PRIMARY KEY,
    version INTEGER NOT NULL DEFAULT 0,
    name VARCHAR(255) NOT NULL,
    bio TEXT,
    profile_pic_url TEXT,
    company VARCHAR(255),
    title VARCHAR(255),
    linkedin_url VARCHAR(255),
    twitter_handle VARCHAR(100),
    github_handle VARCHAR(100),
    website_url VARCHAR(255),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for speaker table
CREATE INDEX idx_speaker_name ON speaker(name);
CREATE INDEX idx_speaker_company ON speaker(company);
CREATE INDEX idx_speaker_active ON speaker(active);
CREATE INDEX idx_speaker_created_at ON speaker(created_at);

-- Add unique constraint on name (case-insensitive)
CREATE UNIQUE INDEX idx_speaker_name_unique ON speaker(LOWER(name));