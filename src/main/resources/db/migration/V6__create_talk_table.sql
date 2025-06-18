-- Create talk table for managing talks within events
CREATE TABLE talk (
    id BIGSERIAL PRIMARY KEY,
    version INTEGER NOT NULL DEFAULT 0,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    duration_minutes INTEGER DEFAULT 45,
    order_index INTEGER DEFAULT 0,
    event_draft_id BIGINT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_talk_event_draft FOREIGN KEY (event_draft_id) REFERENCES event_draft(id) ON DELETE CASCADE
);

-- Create indexes for talk table
CREATE INDEX idx_talk_event_draft_id ON talk(event_draft_id);
CREATE INDEX idx_talk_order_index ON talk(order_index);
CREATE INDEX idx_talk_created_at ON talk(created_at);

-- Create talk_speaker join table for many-to-many relationship
CREATE TABLE talk_speaker (
    talk_id BIGINT NOT NULL,
    speaker_id BIGINT NOT NULL,
    PRIMARY KEY (talk_id, speaker_id),
    CONSTRAINT fk_talk_speaker_talk FOREIGN KEY (talk_id) REFERENCES talk(id) ON DELETE CASCADE,
    CONSTRAINT fk_talk_speaker_speaker FOREIGN KEY (speaker_id) REFERENCES speaker(id) ON DELETE RESTRICT
);

-- Create indexes for talk_speaker table
CREATE INDEX idx_talk_speaker_talk_id ON talk_speaker(talk_id);
CREATE INDEX idx_talk_speaker_speaker_id ON talk_speaker(speaker_id);