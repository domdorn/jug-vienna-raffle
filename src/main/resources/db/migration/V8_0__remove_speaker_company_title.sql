-- Remove company and title columns from speaker table
-- as they are now managed through the speaker_company relationship

ALTER TABLE speaker DROP COLUMN IF EXISTS company;
ALTER TABLE speaker DROP COLUMN IF EXISTS title;