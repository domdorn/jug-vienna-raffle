CREATE TABLE images (
    id BIGSERIAL PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    uuid UUID NOT NULL UNIQUE,
    original_filename VARCHAR(255) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    file_size BIGINT NOT NULL,
    width INTEGER NOT NULL,
    height INTEGER NOT NULL,
    relative_path VARCHAR(500) NOT NULL,
    alt_text TEXT,
    caption TEXT,
    uploaded_at TIMESTAMP WITH TIME ZONE NOT NULL,
    uploaded_by VARCHAR(255)
);

CREATE INDEX idx_images_uuid ON images(uuid);
CREATE INDEX idx_images_uploaded_at ON images(uploaded_at);
CREATE INDEX idx_images_uploaded_by ON images(uploaded_by);

COMMENT ON TABLE images IS 'Stores metadata for uploaded images';
COMMENT ON COLUMN images.uuid IS 'Unique identifier for the image, used in URLs';
COMMENT ON COLUMN images.relative_path IS 'Path to the image file relative to the storage base path';
COMMENT ON COLUMN images.original_filename IS 'Original filename when uploaded';
COMMENT ON COLUMN images.content_type IS 'MIME type of the image';
COMMENT ON COLUMN images.file_size IS 'Size of the image file in bytes';
COMMENT ON COLUMN images.width IS 'Width of the image in pixels';
COMMENT ON COLUMN images.height IS 'Height of the image in pixels';
COMMENT ON COLUMN images.alt_text IS 'Alternative text for accessibility';
COMMENT ON COLUMN images.caption IS 'Caption or description of the image';
COMMENT ON COLUMN images.uploaded_at IS 'Timestamp when the image was uploaded';
COMMENT ON COLUMN images.uploaded_by IS 'Username or identifier of who uploaded the image';