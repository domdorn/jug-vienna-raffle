-- Create sponsorship table
CREATE TABLE sponsorship (
    id BIGSERIAL,
    company_id BIGINT NOT NULL,
    from_date DATE NOT NULL,
    to_date DATE,
    sponsorship_level VARCHAR(50),
    notes TEXT,
    version BIGINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    FOREIGN KEY (company_id) REFERENCES company(id) ON DELETE CASCADE
);

-- Create indexes for sponsorship queries
CREATE INDEX idx_sponsorship_company ON sponsorship(company_id);
CREATE INDEX idx_sponsorship_dates ON sponsorship(from_date, to_date);
-- Note: We can't use CURRENT_DATE in a partial index as it's not immutable
-- Instead, we'll create a regular index on the date columns which will still be efficient
CREATE INDEX idx_sponsorship_to_date ON sponsorship(to_date) WHERE to_date IS NULL;