-- Remove the legacy speaker.profile_image_uuid column.
--
-- It was added in V14_0 and superseded in V20_1 by profile_image_id (FK to image.id).
-- Nothing in the code reads or writes this column any more: reads obtain the image uuid
-- via `image.uuid` joined on profile_image_id (aliased as profile_image_uuid in queries),
-- and writes set profile_image_id. Every speaker that had a value here also has the FK set,
-- so dropping the column loses no photo linkage.
DROP INDEX IF EXISTS idx_speaker_profile_image_uuid;
ALTER TABLE speaker DROP COLUMN IF EXISTS profile_image_uuid;
