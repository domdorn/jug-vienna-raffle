-- Create talk_resource table
CREATE TABLE talk_resource (
    id BIGSERIAL PRIMARY KEY,
    talk_id BIGINT NOT NULL,
    resource_type VARCHAR(20) NOT NULL CHECK (resource_type IN ('SLIDES', 'CODE', 'VIDEO')),
    url VARCHAR(500) NOT NULL,
    title VARCHAR(255),
    order_index INTEGER NOT NULL DEFAULT 0,
    version BIGINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_talk_resource_talk FOREIGN KEY (talk_id) REFERENCES talk(id) ON DELETE CASCADE
);

-- Create indexes
CREATE INDEX idx_talk_resource_talk_id ON talk_resource(talk_id);
CREATE INDEX idx_talk_resource_order ON talk_resource(talk_id, order_index);

-- Migrate existing data from talk table
INSERT INTO talk_resource (talk_id, resource_type, url, order_index)
SELECT id, 'SLIDES', slides_url, 0 FROM talk WHERE slides_url IS NOT NULL AND slides_url != '';

INSERT INTO talk_resource (talk_id, resource_type, url, order_index)
SELECT id, 'CODE', source_code_url, 1 FROM talk WHERE source_code_url IS NOT NULL AND source_code_url != '';

INSERT INTO talk_resource (talk_id, resource_type, url, order_index)
SELECT id, 'VIDEO', video_url, 2 FROM talk WHERE video_url IS NOT NULL AND video_url != '';

-- Drop old columns from talk table
ALTER TABLE talk DROP COLUMN IF EXISTS slides_url;
ALTER TABLE talk DROP COLUMN IF EXISTS source_code_url;
ALTER TABLE talk DROP COLUMN IF EXISTS video_url;