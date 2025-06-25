-- Create domain_events table to capture all actions/events in the system
CREATE TABLE domain_event (
    id BIGSERIAL PRIMARY KEY,
    event_type VARCHAR(255) NOT NULL,
    aggregate_type VARCHAR(255) NOT NULL,
    aggregate_id VARCHAR(255) NOT NULL,
    event_data JSONB NOT NULL,
    metadata JSONB,
    user_id VARCHAR(255),
    occurred_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for efficient querying
CREATE INDEX idx_domain_event_type ON domain_event (event_type);
CREATE INDEX idx_domain_event_aggregate ON domain_event (aggregate_type, aggregate_id);
CREATE INDEX idx_domain_event_occurred_at ON domain_event (occurred_at DESC);
CREATE INDEX idx_domain_event_user_id ON domain_event (user_id);

-- Add some example event types as comments for documentation
COMMENT ON TABLE domain_event IS 'Stores all domain events that occur in the system for audit and event sourcing purposes';
COMMENT ON COLUMN domain_event.event_type IS 'Type of event, e.g., SpeakerCreated, TalkUpdated, EventPublished';
COMMENT ON COLUMN domain_event.aggregate_type IS 'Type of aggregate, e.g., Speaker, Talk, Event, Company';
COMMENT ON COLUMN domain_event.aggregate_id IS 'ID of the aggregate that this event relates to';
COMMENT ON COLUMN domain_event.event_data IS 'JSON payload containing the event data';
COMMENT ON COLUMN domain_event.metadata IS 'Optional metadata like IP address, user agent, etc.';
COMMENT ON COLUMN domain_event.user_id IS 'ID of the user who triggered this event';