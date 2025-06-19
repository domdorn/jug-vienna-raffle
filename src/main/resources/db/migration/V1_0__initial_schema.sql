-- Event table (consolidated from event_draft and meetup_event)
CREATE TABLE event (
    id BIGSERIAL PRIMARY KEY,
    version INTEGER NOT NULL DEFAULT 0,
    
    -- Core event information
    title VARCHAR(80) NOT NULL,
    description TEXT,
    start_date_time TIMESTAMP WITH TIME ZONE NOT NULL,
    duration VARCHAR(20) DEFAULT 'PT2H',
    
    -- Location
    venue_id VARCHAR(50),
    how_to_find_us VARCHAR(1000),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    
    -- Event settings
    status VARCHAR(255) NOT NULL DEFAULT 'DRAFT',
    publish_status VARCHAR(20) DEFAULT 'DRAFT',
    question VARCHAR(250),
    self_rsvp BOOLEAN DEFAULT TRUE,
    
    -- Advanced settings
    featured_photo_id INTEGER,
    event_hosts_json VARCHAR(500),
    topics_json VARCHAR(1000),
    attributes_json VARCHAR(1000),
    
    -- Speaker information
    speaker_name VARCHAR(100),
    speaker_bio TEXT,
    speaker_company VARCHAR(100),
    
    -- Fee settings
    is_paid_event BOOLEAN DEFAULT FALSE,
    fee_amount DOUBLE PRECISION,
    fee_currency VARCHAR(3) DEFAULT 'EUR',
    fee_description VARCHAR(500),
    
    -- RSVP settings
    rsvp_open_time TIMESTAMP WITH TIME ZONE,
    rsvp_close_time TIMESTAMP WITH TIME ZONE,
    guest_limit INTEGER,
    allow_guests BOOLEAN DEFAULT FALSE,
    
    -- Meetup synchronization
    meetup_id VARCHAR(255) UNIQUE,
    sync_status VARCHAR(255) DEFAULT 'NOT_SYNCED',
    last_synced_at TIMESTAMP WITH TIME ZONE,
    token TEXT,
    
    -- Prize/Raffle fields
    prizes_enabled BOOLEAN DEFAULT FALSE,
    raffle_executed_at TIMESTAMP WITH TIME ZONE,
    
    -- Metadata
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    meetup_event_url VARCHAR(500)
);

-- Member table
CREATE TABLE member (
    id BIGSERIAL PRIMARY KEY,
    version INTEGER NOT NULL DEFAULT 0,
    meetup_id VARCHAR(255) UNIQUE,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    last_updated TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Speaker table
CREATE TABLE speaker (
    id BIGSERIAL PRIMARY KEY,
    version INTEGER NOT NULL DEFAULT 0,
    name VARCHAR(255) NOT NULL,
    bio TEXT,
    title VARCHAR(255),
    company VARCHAR(255),
    profile_pic_url VARCHAR(500),
    website_url VARCHAR(500),
    twitter_handle VARCHAR(100),
    linkedin_url VARCHAR(200),
    github_handle VARCHAR(100),
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Create unique index for case-insensitive speaker name
CREATE UNIQUE INDEX uk_speaker_name_ci ON speaker (LOWER(name));

-- Talk table
CREATE TABLE talk (
    id BIGSERIAL PRIMARY KEY,
    version INTEGER NOT NULL DEFAULT 0,
    event_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    order_index INTEGER,
    duration_minutes INTEGER,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_talk_event FOREIGN KEY (event_id) REFERENCES event(id) ON DELETE CASCADE
);

-- Talk-Speaker join table
CREATE TABLE talk_speaker (
    talk_id BIGINT NOT NULL,
    speaker_id BIGINT NOT NULL,
    speaker_order INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (talk_id, speaker_id),
    CONSTRAINT fk_talk_speaker_talk FOREIGN KEY (talk_id) REFERENCES talk(id) ON DELETE CASCADE,
    CONSTRAINT fk_talk_speaker_speaker FOREIGN KEY (speaker_id) REFERENCES speaker(id) ON DELETE CASCADE
);

-- Participant table
CREATE TABLE participant (
    id BIGSERIAL PRIMARY KEY,
    version INTEGER NOT NULL DEFAULT 0,
    event_id BIGINT NOT NULL,
    member_id BIGINT NOT NULL,
    rsvp_id VARCHAR(255),
    rsvp_status VARCHAR(50) NOT NULL,
    attendance_status VARCHAR(50) DEFAULT 'UNKNOWN',
    is_organizer BOOLEAN DEFAULT FALSE,
    has_entered_raffle BOOLEAN DEFAULT FALSE,
    source VARCHAR(50) DEFAULT 'MEETUP',
    last_updated TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_participant_event FOREIGN KEY (event_id) REFERENCES event(id) ON DELETE CASCADE,
    CONSTRAINT fk_participant_member FOREIGN KEY (member_id) REFERENCES member(id),
    CONSTRAINT uk_event_member UNIQUE (event_id, member_id)
);

-- Prize template table
CREATE TABLE prize_template (
    id BIGSERIAL PRIMARY KEY,
    version INTEGER NOT NULL DEFAULT 0,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(2000),
    template_text VARCHAR(4000),
    voucher_code VARCHAR(255),
    valid_until DATE,
    value DECIMAL(10, 2),
    sponsor VARCHAR(255),
    image_url VARCHAR(500),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Prize table
CREATE TABLE prize (
    id BIGSERIAL PRIMARY KEY,
    version INTEGER NOT NULL DEFAULT 0,
    event_id BIGINT NOT NULL,
    prize_template_id BIGINT,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(2000),
    value DECIMAL(10, 2),
    sponsor VARCHAR(255),
    image_url VARCHAR(500),
    voucher_code VARCHAR(255),
    valid_until DATE,
    template_text VARCHAR(4000),
    winner_id BIGINT,
    winner_name VARCHAR(255),
    winner_participant_id BIGINT,
    position INTEGER,
    won_by_participant_id BIGINT,
    won_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_prize_event FOREIGN KEY (event_id) REFERENCES event(id) ON DELETE CASCADE,
    CONSTRAINT fk_prize_template FOREIGN KEY (prize_template_id) REFERENCES prize_template(id),
    CONSTRAINT fk_prize_winner FOREIGN KEY (winner_id) REFERENCES participant(id),
    CONSTRAINT fk_prize_winner_old FOREIGN KEY (won_by_participant_id) REFERENCES participant(id)
);

-- Application user table
CREATE TABLE application_user (
    id BIGSERIAL PRIMARY KEY,
    version INTEGER NOT NULL DEFAULT 0,
    username VARCHAR(255) UNIQUE NOT NULL,
    name VARCHAR(255),
    hashed_password VARCHAR(255),
    profile_picture BYTEA,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- User roles table
CREATE TABLE application_user_roles (
    user_id BIGINT NOT NULL,
    roles VARCHAR(255),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES application_user(id) ON DELETE CASCADE
);

-- Create indexes
CREATE INDEX idx_event_meetup_id ON event(meetup_id);
CREATE INDEX idx_event_status ON event(status);
CREATE INDEX idx_event_start_date ON event(start_date_time);
CREATE INDEX idx_member_meetup_id ON member(meetup_id);
CREATE INDEX idx_member_email ON member(email);
CREATE INDEX idx_participant_event ON participant(event_id);
CREATE INDEX idx_participant_member ON participant(member_id);
CREATE INDEX idx_talk_event ON talk(event_id);
CREATE INDEX idx_prize_event ON prize(event_id);

-- Insert default prize templates
INSERT INTO prize_template (name, description, value, sponsor) VALUES
    ('IntelliJ IDEA License', 'One year license for IntelliJ IDEA Ultimate', 199.00, 'JetBrains'),
    ('Conference Ticket', 'Free ticket to a Java conference', 500.00, 'Conference Sponsor'),
    ('Book Voucher', '50 EUR voucher for technical books', 50.00, 'Book Publisher');