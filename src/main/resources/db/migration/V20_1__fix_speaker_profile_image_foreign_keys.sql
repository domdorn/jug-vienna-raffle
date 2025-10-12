-- Fix speaker profile_image_id foreign keys to match profile_image_uuid
-- This migration ensures that all speaker records with profile_image_uuid
-- have the correct profile_image_id foreign key set

-- Update speakers with NULL profile_image_id but have a profile_image_uuid
UPDATE speaker s
SET profile_image_id = i.id
FROM image i
WHERE s.profile_image_uuid = i.uuid
  AND s.profile_image_id IS NULL;

-- Update speakers with mismatched profile_image_id
UPDATE speaker s
SET profile_image_id = i.id
FROM image i
WHERE s.profile_image_uuid = i.uuid
  AND s.profile_image_id != i.id;

-- Optional: Clear profile_image_uuid for speakers without a matching image
-- (This handles cases where the UUID exists but the image record doesn't)
UPDATE speaker
SET profile_image_uuid = NULL
WHERE profile_image_uuid IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM image
    WHERE image.uuid = speaker.profile_image_uuid
  );
