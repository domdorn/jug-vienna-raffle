-- Add image references to speaker and company tables

-- Add profile_image_id to speaker table
ALTER TABLE speaker 
ADD COLUMN profile_image_id BIGINT,
ADD CONSTRAINT fk_speaker_profile_image 
    FOREIGN KEY (profile_image_id) 
    REFERENCES images(id) 
    ON DELETE SET NULL;

-- Add index for better performance
CREATE INDEX idx_speaker_profile_image_id ON speaker(profile_image_id);

-- Add logo_image_id to company table
ALTER TABLE company 
ADD COLUMN logo_image_id BIGINT,
ADD CONSTRAINT fk_company_logo_image 
    FOREIGN KEY (logo_image_id) 
    REFERENCES images(id) 
    ON DELETE SET NULL;

-- Add index for better performance
CREATE INDEX idx_company_logo_image_id ON company(logo_image_id);

-- Comments
COMMENT ON COLUMN speaker.profile_image_id IS 'Reference to the speaker profile image in the images table';
COMMENT ON COLUMN company.logo_image_id IS 'Reference to the company logo image in the images table';