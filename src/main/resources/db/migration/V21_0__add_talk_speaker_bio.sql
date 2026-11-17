-- Per-talk speaker bio override.
-- A speaker's bio changes over time; this stores the bio as it was for a specific talk.
-- A row present means an override is set for that (talk, speaker); absence means the
-- consumer falls back to the speaker's current default bio (speaker.bio).
CREATE TABLE talk_speaker_bio (
    talk_id    BIGINT NOT NULL,
    speaker_id BIGINT NOT NULL,
    bio        TEXT   NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_talk_speaker_bio PRIMARY KEY (talk_id, speaker_id),
    CONSTRAINT fk_talk_speaker_bio_talk FOREIGN KEY (talk_id) REFERENCES talk(id) ON DELETE CASCADE,
    CONSTRAINT fk_talk_speaker_bio_speaker FOREIGN KEY (speaker_id) REFERENCES speaker(id) ON DELETE CASCADE
);
