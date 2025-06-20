-- Create locations table
CREATE TABLE locations (
    id BIGSERIAL PRIMARY KEY,
    version INTEGER NOT NULL DEFAULT 0,
    meetup_venue_id VARCHAR(255) UNIQUE,
    name VARCHAR(255) NOT NULL,
    address VARCHAR(500),
    city VARCHAR(255),
    country VARCHAR(255),
    postal_code VARCHAR(50),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    directions TEXT,
    access_notes TEXT,
    is_default BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes
CREATE INDEX idx_locations_meetup_venue_id ON locations(meetup_venue_id);
CREATE INDEX idx_locations_is_default ON locations(is_default);

-- Add location_id to event table
ALTER TABLE event ADD COLUMN location_id BIGINT;
ALTER TABLE event ADD CONSTRAINT fk_event_location 
    FOREIGN KEY (location_id) REFERENCES locations(id);