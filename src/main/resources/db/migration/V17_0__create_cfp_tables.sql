-- Call for Papers (CFP) System Tables

-- CFP Speaker Registration table (for speakers who self-register)
CREATE TABLE cfp_speaker_registration (
    id BIGSERIAL PRIMARY KEY,
    version INTEGER NOT NULL DEFAULT 0,
    
    -- Basic info
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    bio TEXT NOT NULL,
    
    -- Social profiles
    github_handle VARCHAR(100),
    linkedin_url VARCHAR(500),
    twitter_handle VARCHAR(100),
    profile_pic_url VARCHAR(500),
    
    -- Registration metadata
    registration_token VARCHAR(255) UNIQUE,
    email_verified BOOLEAN DEFAULT FALSE,
    email_verification_token VARCHAR(255),
    email_verification_sent_at TIMESTAMP WITH TIME ZONE,
    
    -- Link to speaker table once approved
    speaker_id BIGINT,
    approved BOOLEAN DEFAULT FALSE,
    approved_at TIMESTAMP WITH TIME ZONE,
    approved_by VARCHAR(255),
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_cfp_speaker_registration_speaker FOREIGN KEY (speaker_id) REFERENCES speaker(id)
);

-- Potential event dates for CFP
CREATE TABLE cfp_event_date (
    id BIGSERIAL PRIMARY KEY,
    version INTEGER NOT NULL DEFAULT 0,
    
    -- Event date info
    potential_date DATE NOT NULL,
    start_time TIME,
    end_time TIME,
    venue_name VARCHAR(255),
    notes TEXT,
    
    -- Status
    is_active BOOLEAN DEFAULT TRUE,
    is_confirmed BOOLEAN DEFAULT FALSE,
    confirmed_event_id BIGINT,
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_cfp_event_date_event FOREIGN KEY (confirmed_event_id) REFERENCES event(id),
    CONSTRAINT uk_cfp_event_date_potential_date UNIQUE (potential_date)
);

-- Talk proposals
CREATE TABLE cfp_proposal (
    id BIGSERIAL PRIMARY KEY,
    version INTEGER NOT NULL DEFAULT 0,
    
    -- Speaker info
    cfp_speaker_registration_id BIGINT NOT NULL,
    
    -- Talk info
    title VARCHAR(255) NOT NULL,
    abstract TEXT NOT NULL,
    description TEXT,
    duration_minutes INTEGER DEFAULT 45,
    talk_type VARCHAR(50), -- 'PRESENTATION', 'WORKSHOP', 'LIGHTNING_TALK'
    difficulty_level VARCHAR(50), -- 'BEGINNER', 'INTERMEDIATE', 'ADVANCED'
    tags TEXT, -- comma-separated tags
    
    -- Additional info
    target_audience TEXT,
    prerequisites TEXT,
    speaker_notes TEXT, -- internal notes from speaker
    
    -- Resources
    slides_url VARCHAR(500),
    repo_url VARCHAR(500),
    
    -- Status
    status VARCHAR(50) DEFAULT 'SUBMITTED', -- 'SUBMITTED', 'UNDER_REVIEW', 'ACCEPTED', 'REJECTED', 'WITHDRAWN'
    review_notes TEXT,
    reviewed_by VARCHAR(255),
    reviewed_at TIMESTAMP WITH TIME ZONE,
    
    -- Notification preferences
    notification_days_before INTEGER DEFAULT 14, -- How many days before event to notify speaker
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_cfp_proposal_speaker FOREIGN KEY (cfp_speaker_registration_id) REFERENCES cfp_speaker_registration(id)
);

-- Speaker availability for proposed dates
CREATE TABLE cfp_proposal_availability (
    id BIGSERIAL PRIMARY KEY,
    
    cfp_proposal_id BIGINT NOT NULL,
    cfp_event_date_id BIGINT NOT NULL,
    is_available BOOLEAN DEFAULT TRUE,
    availability_notes TEXT,
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_cfp_availability_proposal FOREIGN KEY (cfp_proposal_id) REFERENCES cfp_proposal(id) ON DELETE CASCADE,
    CONSTRAINT fk_cfp_availability_date FOREIGN KEY (cfp_event_date_id) REFERENCES cfp_event_date(id) ON DELETE CASCADE,
    CONSTRAINT uk_cfp_availability_proposal_date UNIQUE (cfp_proposal_id, cfp_event_date_id)
);

-- Track when proposals are scheduled for actual events
CREATE TABLE cfp_proposal_scheduling (
    id BIGSERIAL PRIMARY KEY,
    
    cfp_proposal_id BIGINT NOT NULL,
    event_id BIGINT NOT NULL,
    talk_id BIGINT,
    
    scheduled_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    scheduled_by VARCHAR(255),
    
    -- Notification tracking
    speaker_notified BOOLEAN DEFAULT FALSE,
    speaker_notified_at TIMESTAMP WITH TIME ZONE,
    speaker_confirmed BOOLEAN DEFAULT FALSE,
    speaker_confirmed_at TIMESTAMP WITH TIME ZONE,
    
    CONSTRAINT fk_cfp_scheduling_proposal FOREIGN KEY (cfp_proposal_id) REFERENCES cfp_proposal(id),
    CONSTRAINT fk_cfp_scheduling_event FOREIGN KEY (event_id) REFERENCES event(id),
    CONSTRAINT fk_cfp_scheduling_talk FOREIGN KEY (talk_id) REFERENCES talk(id),
    CONSTRAINT uk_cfp_scheduling_proposal_event UNIQUE (cfp_proposal_id, event_id)
);

-- CFP review comments/ratings
CREATE TABLE cfp_proposal_review (
    id BIGSERIAL PRIMARY KEY,
    
    cfp_proposal_id BIGINT NOT NULL,
    reviewer_username VARCHAR(255) NOT NULL,
    rating INTEGER CHECK (rating >= 1 AND rating <= 5),
    comments TEXT,
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_cfp_review_proposal FOREIGN KEY (cfp_proposal_id) REFERENCES cfp_proposal(id) ON DELETE CASCADE,
    CONSTRAINT uk_cfp_review_proposal_reviewer UNIQUE (cfp_proposal_id, reviewer_username)
);

-- Indexes for performance
CREATE INDEX idx_cfp_speaker_email ON cfp_speaker_registration(email);
CREATE INDEX idx_cfp_speaker_token ON cfp_speaker_registration(registration_token);
CREATE INDEX idx_cfp_speaker_verification ON cfp_speaker_registration(email_verification_token);
CREATE INDEX idx_cfp_proposal_speaker ON cfp_proposal(cfp_speaker_registration_id);
CREATE INDEX idx_cfp_proposal_status ON cfp_proposal(status);
CREATE INDEX idx_cfp_event_date_active ON cfp_event_date(is_active, potential_date);
CREATE INDEX idx_cfp_availability_proposal ON cfp_proposal_availability(cfp_proposal_id);
CREATE INDEX idx_cfp_availability_date ON cfp_proposal_availability(cfp_event_date_id);