-- Add resource URL columns to talk table
ALTER TABLE talk 
ADD COLUMN IF NOT EXISTS slides_url VARCHAR(500),
ADD COLUMN IF NOT EXISTS source_code_url VARCHAR(500),
ADD COLUMN IF NOT EXISTS video_url VARCHAR(500);

-- Add comments
COMMENT ON COLUMN talk.slides_url IS 'URL to presentation slides';
COMMENT ON COLUMN talk.source_code_url IS 'URL to source code repository';
COMMENT ON COLUMN talk.video_url IS 'URL to video recording';