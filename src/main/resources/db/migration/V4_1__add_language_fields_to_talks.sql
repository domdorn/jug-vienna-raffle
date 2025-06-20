-- Add language fields to talk table
ALTER TABLE talk ADD COLUMN talk_language VARCHAR(10);
ALTER TABLE talk ADD COLUMN slides_language VARCHAR(10);