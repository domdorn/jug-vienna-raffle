-- Create company table
CREATE TABLE company (
    id BIGSERIAL,
    name VARCHAR(255) NOT NULL UNIQUE,
    logo_url VARCHAR(500),
    website_url VARCHAR(500),
    description TEXT,
    version BIGINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);

-- Create speaker_company relationship table
CREATE TABLE speaker_company (
    id BIGSERIAL,
    speaker_id BIGINT NOT NULL,
    company_id BIGINT NOT NULL,
    start_date DATE,
    end_date DATE,
    job_title VARCHAR(255),
    is_current BOOLEAN DEFAULT TRUE,
    version BIGINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    FOREIGN KEY (speaker_id) REFERENCES speaker(id) ON DELETE CASCADE,
    FOREIGN KEY (company_id) REFERENCES company(id) ON DELETE CASCADE,
    CONSTRAINT idx_speaker_company_speaker_company UNIQUE (speaker_id, company_id, start_date)
);

-- Create indexes for speaker_company table
CREATE INDEX idx_speaker_company_speaker ON speaker_company(speaker_id);
CREATE INDEX idx_speaker_company_company ON speaker_company(company_id);
CREATE INDEX idx_speaker_company_dates ON speaker_company(start_date, end_date);

-- Add index on company name for faster lookups
CREATE INDEX idx_company_name ON company(name);