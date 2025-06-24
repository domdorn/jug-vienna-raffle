-- Add UUID columns directly to speaker and company tables for easier access
-- These will store the UUID from the images table

ALTER TABLE speaker 
ADD COLUMN profile_image_uuid UUID;

ALTER TABLE company 
ADD COLUMN logo_image_uuid UUID;

-- Update existing data by joining with images table
UPDATE speaker s
SET profile_image_uuid = i.uuid
FROM images i
WHERE s.profile_image_id = i.id;

UPDATE company c
SET logo_image_uuid = i.uuid
FROM images i
WHERE c.logo_image_id = i.id;

-- Add indexes for performance
CREATE INDEX idx_speaker_profile_image_uuid ON speaker(profile_image_uuid);
CREATE INDEX idx_company_logo_image_uuid ON company(logo_image_uuid);

-- Add comments
COMMENT ON COLUMN speaker.profile_image_uuid IS 'UUID of the profile image for direct access';
COMMENT ON COLUMN company.logo_image_uuid IS 'UUID of the logo image for direct access';