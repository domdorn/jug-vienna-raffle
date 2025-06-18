-- V7: Consolidate event structure - merge event_draft, meetup_event, and raffle into unified event table

-- First, rename event_draft table to event
ALTER TABLE event_draft RENAME TO event;

-- Rename the sequence to match the new table name
ALTER SEQUENCE event_draft_id_seq RENAME TO event_id_seq;

-- Add fields from meetup_event table
ALTER TABLE event 
ADD COLUMN IF NOT EXISTS meetup_id VARCHAR(255) UNIQUE,
ADD COLUMN IF NOT EXISTS sync_status VARCHAR(50) DEFAULT 'NOT_SYNCED',
ADD COLUMN IF NOT EXISTS last_synced_at TIMESTAMP,
ADD COLUMN IF NOT EXISTS token TEXT;

-- Add prize-related fields from raffle structure
ALTER TABLE event
ADD COLUMN IF NOT EXISTS prizes_enabled BOOLEAN DEFAULT FALSE,
ADD COLUMN IF NOT EXISTS raffle_executed_at TIMESTAMP;

-- Note: We keep the existing status values for backward compatibility
-- The application code will handle the terminology change

-- Migrate data from meetup_event table to event table
-- Only migrate events that meet the date constraint (after 2020-01-01)
INSERT INTO event (
    id, version, title, description, start_date_time, 
    meetup_id, meetup_event_url, sync_status, last_synced_at, token,
    status, created_at, updated_at
)
SELECT 
    nextval('event_id_seq'), 
    me.version,
    me.title, 
    me.description, 
    me.date_time,
    me.meetup_id,
    me.event_url,
    'SYNCED',
    me.last_updated,
    me.token,
    'PUBLISHED',
    me.last_updated,
    me.last_updated
FROM meetup_event me
WHERE NOT EXISTS (
    SELECT 1 FROM event e WHERE e.meetup_id = me.meetup_id
)
AND me.date_time > '2020-01-01'::timestamp;

-- Update existing event records that were published to meetup
UPDATE event e
SET 
    meetup_id = me.meetup_id,
    sync_status = 'SYNCED',
    last_synced_at = me.last_updated,
    token = me.token
FROM meetup_event me
WHERE e.meetup_event_id = me.id::text;

-- Drop prize table if it exists from previous failed migrations
DROP TABLE IF EXISTS prize CASCADE;

-- Create prizes table to replace raffle_prize
CREATE TABLE IF NOT EXISTS prize (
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

DROP SEQUENCE IF EXISTS prize_seq;
CREATE SEQUENCE IF NOT EXISTS prize_seq START WITH 1 INCREMENT BY 50;
CREATE INDEX IF NOT EXISTS idx_prize_event_id ON prize(event_id);

-- Note: raffle_prize table doesn't exist in the current schema
-- Prizes will be created directly through the application

-- Update participant table to reference event instead of meetup_event
ALTER TABLE participant ADD COLUMN IF NOT EXISTS event_id BIGINT;

UPDATE participant p
SET event_id = e.id
FROM meetup_event me
JOIN event e ON e.meetup_id = me.meetup_id
WHERE p.meetup_event_id = me.id;

ALTER TABLE participant 
    DROP CONSTRAINT IF EXISTS participant_meetup_event_id_fkey,
    ADD CONSTRAINT fk_participant_event FOREIGN KEY (event_id) REFERENCES event(id);

-- Update talk table foreign key names
ALTER TABLE talk 
    DROP CONSTRAINT IF EXISTS talk_event_draft_id_fkey,
    ADD CONSTRAINT fk_talk_event FOREIGN KEY (event_draft_id) REFERENCES event(id);

-- Rename event_draft_id to event_id in talk table
ALTER TABLE talk RENAME COLUMN event_draft_id TO event_id;

-- Create indexes for performance
CREATE INDEX IF NOT EXISTS idx_event_meetup_id ON event(meetup_id);
CREATE INDEX IF NOT EXISTS idx_event_sync_status ON event(sync_status);
CREATE INDEX IF NOT EXISTS idx_participant_event_id ON participant(event_id);

-- Drop obsolete tables (in correct order due to foreign keys)
DROP TABLE IF EXISTS raffle CASCADE;
DROP TABLE IF EXISTS meetup_event CASCADE;

-- Drop obsolete columns
ALTER TABLE participant DROP COLUMN IF EXISTS meetup_event_id;
ALTER TABLE event DROP COLUMN IF EXISTS meetup_event_id;

-- Update sequences
DROP SEQUENCE IF EXISTS raffle_seq;
DROP SEQUENCE IF EXISTS meetup_event_seq;