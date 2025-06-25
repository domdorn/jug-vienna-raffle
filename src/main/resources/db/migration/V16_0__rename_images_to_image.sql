-- Drop foreign key constraints that reference images table
ALTER TABLE speaker DROP CONSTRAINT IF EXISTS fk_speaker_profile_image;
ALTER TABLE company DROP CONSTRAINT IF EXISTS fk_company_logo_image;

-- Rename images table to image for consistency with other tables
ALTER TABLE images RENAME TO image;

-- Update index names
ALTER INDEX idx_images_uuid RENAME TO idx_image_uuid;
ALTER INDEX idx_images_uploaded_at RENAME TO idx_image_uploaded_at;
ALTER INDEX idx_images_uploaded_by RENAME TO idx_image_uploaded_by;

-- Recreate foreign key constraints with the new table name
ALTER TABLE speaker 
ADD CONSTRAINT fk_speaker_profile_image 
    FOREIGN KEY (profile_image_id) 
    REFERENCES image(id) 
    ON DELETE SET NULL;

ALTER TABLE company 
ADD CONSTRAINT fk_company_logo_image 
    FOREIGN KEY (logo_image_id) 
    REFERENCES image(id) 
    ON DELETE SET NULL;

-- Update comments
COMMENT ON TABLE image IS 'Stores metadata for uploaded images';
COMMENT ON COLUMN speaker.profile_image_id IS 'Reference to the speaker profile image in the image table';
COMMENT ON COLUMN company.logo_image_id IS 'Reference to the company logo image in the image table';