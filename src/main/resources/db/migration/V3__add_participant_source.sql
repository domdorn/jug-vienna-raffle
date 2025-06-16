-- Add source column to participant table to track data origin
ALTER TABLE participant ADD COLUMN source VARCHAR(20) DEFAULT 'MEETUP';

-- Update existing participants to have MEETUP as source
UPDATE participant SET source = 'MEETUP' WHERE source IS NULL;

-- Make source column not null
ALTER TABLE participant ALTER COLUMN source SET NOT NULL;