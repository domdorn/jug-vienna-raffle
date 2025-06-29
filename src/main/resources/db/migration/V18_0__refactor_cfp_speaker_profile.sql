-- Refactor CFP Speaker Registration to Speaker Profile
-- Allow any authenticated user to create a speaker profile

-- Drop the unique constraint on email since multiple users might use the same email
ALTER TABLE cfp_speaker_registration DROP CONSTRAINT IF EXISTS cfp_speaker_registration_email_key;

-- Add user_id to link to the authenticated user (Keycloak ID)
ALTER TABLE cfp_speaker_registration ADD COLUMN IF NOT EXISTS user_id VARCHAR(255);

-- Remove fields that are no longer needed for the new flow
ALTER TABLE cfp_speaker_registration DROP COLUMN IF EXISTS registration_token;
ALTER TABLE cfp_speaker_registration DROP COLUMN IF EXISTS email_verified;
ALTER TABLE cfp_speaker_registration DROP COLUMN IF EXISTS email_verification_token;
ALTER TABLE cfp_speaker_registration DROP COLUMN IF EXISTS email_verification_sent_at;
ALTER TABLE cfp_speaker_registration DROP COLUMN IF EXISTS approved;
ALTER TABLE cfp_speaker_registration DROP COLUMN IF EXISTS approved_at;
ALTER TABLE cfp_speaker_registration DROP COLUMN IF EXISTS approved_by;

-- Rename table to better reflect its purpose
ALTER TABLE cfp_speaker_registration RENAME TO cfp_speaker_profile;

-- Add unique constraint on user_id (one speaker profile per user)
ALTER TABLE cfp_speaker_profile ADD CONSTRAINT uk_cfp_speaker_profile_user_id UNIQUE (user_id);

-- Update foreign key constraint name
ALTER TABLE cfp_speaker_profile DROP CONSTRAINT IF EXISTS fk_cfp_speaker_registration_speaker;
ALTER TABLE cfp_speaker_profile ADD CONSTRAINT fk_cfp_speaker_profile_speaker FOREIGN KEY (speaker_id) REFERENCES speaker(id);

-- Update the cfp_proposal table foreign key
ALTER TABLE cfp_proposal RENAME COLUMN cfp_speaker_registration_id TO cfp_speaker_profile_id;
ALTER TABLE cfp_proposal DROP CONSTRAINT IF EXISTS fk_cfp_proposal_speaker_registration;
ALTER TABLE cfp_proposal ADD CONSTRAINT fk_cfp_proposal_speaker_profile FOREIGN KEY (cfp_speaker_profile_id) REFERENCES cfp_speaker_profile(id);

-- Create index on user_id for faster lookups
CREATE INDEX IF NOT EXISTS idx_cfp_speaker_profile_user_id ON cfp_speaker_profile(user_id);