-- Fix meetup_event_url for events that were imported from Meetup
-- These events have meetup_id set but meetup_event_url is null
UPDATE event
SET meetup_event_url = CONCAT('https://www.meetup.com/java-vienna/events/', meetup_id)
WHERE meetup_id IS NOT NULL
  AND meetup_event_url IS NULL;

-- Also ensure these events are marked as PUBLISHED if they aren't already
UPDATE event 
SET status = 'PUBLISHED',
    publish_status = 'PUBLISHED'
WHERE meetup_id IS NOT NULL 
  AND status != 'PUBLISHED';