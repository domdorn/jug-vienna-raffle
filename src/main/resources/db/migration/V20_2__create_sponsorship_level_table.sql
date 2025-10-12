-- Create sponsorship_level table to replace free-text sponsorship levels
-- This migration normalizes sponsorship levels into a separate table

-- Create the sponsorship_level table
CREATE TABLE sponsorship_level (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    display_order INT NOT NULL,
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0
);

CREATE INDEX idx_sponsorship_level_display_order ON sponsorship_level(display_order);

-- Insert the standard sponsorship levels
-- Diamond is highest (display_order 1), then Gold, then others
INSERT INTO sponsorship_level (name, display_order, description) VALUES
    ('Diamond', 1, 'Premium sponsorship level with maximum visibility and benefits'),
    ('Gold', 2, 'High-tier sponsorship level with excellent visibility'),
    ('Room Sponsor', 3, 'Sponsor of the event venue'),
    ('Raffle Sponsor', 4, 'Sponsor providing prizes for event raffles'),
    ('Event Sponsor', 5, 'Sponsor of individual events');

-- Add the new foreign key column to sponsorship table
ALTER TABLE sponsorship ADD COLUMN sponsorship_level_id BIGINT;

-- Migrate existing data from text column to foreign key
UPDATE sponsorship SET sponsorship_level_id = (
    SELECT id FROM sponsorship_level WHERE name = sponsorship.sponsorship_level
)
WHERE sponsorship_level IS NOT NULL;

-- Add foreign key constraint
ALTER TABLE sponsorship
    ADD CONSTRAINT fk_sponsorship_level
    FOREIGN KEY (sponsorship_level_id)
    REFERENCES sponsorship_level(id);

-- Create index for the foreign key
CREATE INDEX idx_sponsorship_level_id ON sponsorship(sponsorship_level_id);

-- Drop the old text column (after migration is complete and verified)
ALTER TABLE sponsorship DROP COLUMN sponsorship_level;
