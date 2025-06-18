-- Create event_draft table for local event creation before Meetup publication
CREATE TABLE IF NOT EXISTS event_draft (
    id BIGSERIAL PRIMARY KEY,
    
    -- Core event information
    title VARCHAR(80) NOT NULL,
    description TEXT,
    start_date_time TIMESTAMP WITH TIME ZONE NOT NULL,
    duration VARCHAR(20) DEFAULT 'PT2H',
    
    -- Location information
    venue_id VARCHAR(50),
    how_to_find_us VARCHAR(1000),
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    
    -- Event settings
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    publish_status VARCHAR(20) DEFAULT 'DRAFT',
    question VARCHAR(250),
    self_rsvp BOOLEAN DEFAULT TRUE,
    
    -- Advanced settings
    featured_photo_id INTEGER,
    event_hosts VARCHAR(500), -- JSON array of member IDs
    topics VARCHAR(1000),      -- JSON array of topic IDs
    attributes VARCHAR(1000),  -- JSON array of attribute IDs
    
    -- Speaker information
    speaker_name VARCHAR(100),
    speaker_bio TEXT,
    speaker_company VARCHAR(100),
    
    -- Fee settings (for paid events)
    is_paid_event BOOLEAN DEFAULT FALSE,
    fee_amount DECIMAL(10, 2),
    fee_currency VARCHAR(3) DEFAULT 'EUR',
    fee_description VARCHAR(500),
    
    -- RSVP settings
    rsvp_open_time TIMESTAMP WITH TIME ZONE,
    rsvp_close_time TIMESTAMP WITH TIME ZONE,
    guest_limit INTEGER,
    allow_guests BOOLEAN DEFAULT FALSE,
    
    -- Metadata
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    meetup_event_id VARCHAR(50),
    meetup_event_url VARCHAR(500),
    
    -- Constraints
    CONSTRAINT chk_event_draft_status CHECK (status IN ('DRAFT', 'READY_TO_PUBLISH', 'PUBLISHED', 'PUBLISH_FAILED')),
    CONSTRAINT chk_publish_status CHECK (publish_status IN ('DRAFT', 'PUBLISHED')),
    CONSTRAINT chk_title_length CHECK (LENGTH(title) >= 1 AND LENGTH(title) <= 80),
    CONSTRAINT chk_description_length CHECK (LENGTH(description) <= 50000),
    CONSTRAINT chk_question_length CHECK (LENGTH(question) <= 250),
    CONSTRAINT chk_fee_amount CHECK (fee_amount IS NULL OR fee_amount >= 0),
    CONSTRAINT chk_guest_limit CHECK (guest_limit IS NULL OR guest_limit > 0),
    CONSTRAINT chk_start_date_future CHECK (start_date_time > '2020-01-01'::timestamp)
);

-- Indexes for common queries
CREATE INDEX idx_event_draft_status ON event_draft(status);
CREATE INDEX idx_event_draft_start_date ON event_draft(start_date_time);
CREATE INDEX idx_event_draft_created_at ON event_draft(created_at);
CREATE INDEX idx_event_draft_updated_at ON event_draft(updated_at);
CREATE INDEX idx_event_draft_meetup_event_id ON event_draft(meetup_event_id);
CREATE INDEX idx_event_draft_title ON event_draft(title);

-- Index for finding upcoming events
CREATE INDEX idx_event_draft_upcoming ON event_draft(start_date_time, status);

-- Index for published events
CREATE INDEX idx_event_draft_published ON event_draft(status, start_date_time) WHERE status = 'PUBLISHED';

-- Unique constraint to prevent duplicate events
CREATE UNIQUE INDEX idx_event_draft_unique_title_date ON event_draft(title, start_date_time);