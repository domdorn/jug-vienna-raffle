# JUG Vienna Raffle Application - Use Cases

This document provides a comprehensive overview of all use cases in the JUG Vienna Raffle application, following a structured format that includes actors, preconditions, flows, and monitoring aspects.

## Recent Updates (v2.0)

The following enhanced features have been added to improve user experience and functionality:

- **Resource Links for Talks**: Speakers can now share slides, source code, and video recordings
- **Enhanced Prize Management**: Full template support with grid view and comprehensive CRUD operations
- **Participant Attendance Management**: Complete list view with bulk operations and privacy mode
- **Public Event Details**: Rich public view with talk resources and speaker social links
- **Speaker Social Media Integration**: LinkedIn, Twitter, GitHub, and website links for speakers

## Table of Contents

1. [Event Management Use Cases](#event-management-use-cases)
2. [Speaker Management Use Cases](#speaker-management-use-cases)
3. [Talk Management Use Cases](#talk-management-use-cases)
4. [Raffle Management Use Cases](#raffle-management-use-cases)
5. [Member Management Use Cases](#member-management-use-cases)
6. [Enhanced Features Use Cases](#enhanced-features-use-cases)
7. [Meetup Integration Use Cases](#meetup-integration-use-cases)

---

## Event Management Use Cases

### UC001: Create Event Draft

**Short Description**: Admin creates a new event draft for a future JUG Vienna meetup.

**Actors**: 
- Primary: Event Administrator
- Secondary: System

**Trigger**: Admin clicks "Create Event" button in the Events Admin view.

**Preconditions**:
- User must be authenticated and have admin role
- User must be on the Events Admin page

**Normal Flow**:
1. Admin navigates to Events Admin section
2. Admin clicks "Create Event" button
3. System displays event creation form
4. Admin enters event details:
   - Title (required)
   - Description
   - Date and time
   - Duration
   - Venue selection (online/physical)
   - Guest limit
   - RSVP requirements
5. Admin saves the draft
6. System creates event with DRAFT status
7. System displays success notification

**Alternative Flows**:
- A1: Required fields missing
  - System displays validation errors
  - Admin corrects errors and resubmits
- A2: Date in the past
  - System prevents submission
  - Admin selects future date

**Result**: New event draft created and stored in the system with DRAFT status.

**Extensions**: 
- UC002: Import Event from Meetup
- UC003: Edit Event Draft

**KPIs and Monitoring**:
- Average time to create event
- Number of validation errors per creation
- Draft to published conversion rate

---

### UC002: Import Event from Meetup

**Short Description**: Admin imports event details from Meetup API to create local event draft.

**Actors**:
- Primary: Event Administrator
- Secondary: Meetup API, System

**Trigger**: Admin clicks "Import from Meetup" button.

**Preconditions**:
- User must be authenticated with admin role
- Meetup API credentials must be configured
- Active internet connection

**Normal Flow**:
1. Admin clicks "Import from Meetup" button
2. System fetches available events from Meetup API
3. System displays list of importable events
4. Admin selects event(s) to import
5. System creates local event draft(s) with Meetup data
6. System marks events as synced with Meetup
7. System displays success notification

**Alternative Flows**:
- A1: Meetup API unavailable
  - System displays error message
  - Admin can retry later
- A2: Event already exists locally
  - System prompts for update confirmation
  - Admin chooses to update or skip

**Result**: Meetup events imported as local drafts with sync status tracked.

**Extensions**:
- UC003: Edit Event Draft
- UC007: Sync Event with Meetup

**KPIs and Monitoring**:
- Import success rate
- API response time
- Number of events imported per session

---

### UC003: Edit Event Draft

**Short Description**: Admin modifies details of an existing event draft.

**Actors**:
- Primary: Event Administrator
- Secondary: System

**Trigger**: Admin clicks on an event draft in the list view.

**Preconditions**:
- Event draft must exist
- User must have admin role
- Event must be in DRAFT or READY_TO_PUBLISH status

**Normal Flow**:
1. Admin navigates to event list
2. Admin clicks on event to edit
3. System displays event edit form with current data
4. Admin modifies desired fields
5. Admin adds/removes talks (UC011)
6. Admin adds/removes speakers (UC012)
7. Admin saves changes
8. System validates and updates event
9. System displays success notification

**Alternative Flows**:
- A1: Event already published
  - Limited fields are editable
  - System warns about Meetup sync implications
- A2: Validation errors
  - System displays field-specific errors
  - Admin corrects and resubmits

**Result**: Event draft updated with new information.

**Extensions**:
- UC011: Manage Event Talks
- UC012: Assign Speakers to Event
- UC005: Publish Event to Meetup

**KPIs and Monitoring**:
- Edit frequency per event
- Common fields modified
- Time between creation and first edit

---

### UC004: Mark Event Ready to Publish

**Short Description**: Admin marks a draft event as ready for publication to Meetup.

**Actors**:
- Primary: Event Administrator
- Secondary: System

**Trigger**: Admin clicks "Ready to Publish" button on event draft.

**Preconditions**:
- Event must be in DRAFT status
- All required fields must be completed
- At least one talk must be added
- At least one speaker must be assigned

**Normal Flow**:
1. Admin reviews event draft details
2. Admin clicks "Ready to Publish" button
3. System validates event completeness
4. System updates status to READY_TO_PUBLISH
5. System enables "Publish to Meetup" button
6. System displays status change notification

**Alternative Flows**:
- A1: Missing required information
  - System displays list of missing items
  - Admin must complete before marking ready
- A2: No talks or speakers
  - System prompts to add talks/speakers
  - Admin adds required information

**Result**: Event status changed to READY_TO_PUBLISH, enabling publication.

**Extensions**:
- UC005: Publish Event to Meetup

**KPIs and Monitoring**:
- Time from draft to ready status
- Percentage of drafts marked ready
- Common validation failures

---

### UC005: Publish Event to Meetup

**Short Description**: Admin publishes a ready event to Meetup platform.

**Actors**:
- Primary: Event Administrator
- Secondary: Meetup API, System

**Trigger**: Admin clicks "Publish to Meetup" button on ready event.

**Preconditions**:
- Event must be in READY_TO_PUBLISH status
- Meetup API credentials must be valid
- Active internet connection

**Normal Flow**:
1. Admin clicks "Publish to Meetup" button
2. System generates Meetup description from talks/speakers
3. System sends event data to Meetup API
4. Meetup API creates/updates event
5. System stores Meetup event ID
6. System updates status to PUBLISHED
7. System displays success with Meetup URL

**Alternative Flows**:
- A1: Meetup API error
  - System displays error details
  - Status changes to FAILED
  - Admin can retry after fixing issues
- A2: Network failure
  - System displays connection error
  - Event remains in READY_TO_PUBLISH
  - Admin can retry

**Result**: Event published to Meetup with local status updated and Meetup ID stored.

**Extensions**:
- UC007: Sync Event with Meetup

**KPIs and Monitoring**:
- Publication success rate
- API response time
- Time from ready to published

---

## Speaker Management Use Cases

### UC006: Create Speaker Profile

**Short Description**: Admin creates a new speaker profile in the system.

**Actors**:
- Primary: Event Administrator
- Secondary: System

**Trigger**: Admin clicks "Add Speaker" button in Speakers view.

**Preconditions**:
- User must have admin role
- User must be in Speakers management section

**Normal Flow**:
1. Admin navigates to Speakers section
2. Admin clicks "Add Speaker" button
3. System displays speaker creation form
4. Admin enters speaker details:
   - Name (required, must be unique)
   - Bio/Description
   - Company
   - Title/Position
   - Profile photo URL
   - Social links (Twitter, GitHub, Website)
5. Admin saves speaker profile
6. System validates uniqueness of name
7. System creates speaker as active
8. System displays success notification

**Alternative Flows**:
- A1: Duplicate speaker name
  - System displays error about existing speaker
  - Admin modifies name or cancels
- A2: Invalid photo URL
  - System displays validation error
  - Admin corrects URL or leaves empty

**Result**: New active speaker profile created and available for event assignment.

**Extensions**:
- UC012: Assign Speakers to Event

**KPIs and Monitoring**:
- Number of speakers created per month
- Speaker profile completeness rate
- Photo URL validity rate

---

### UC007: Search and Filter Speakers

**Short Description**: Admin searches for speakers by name or filters by status.

**Actors**:
- Primary: Event Administrator
- Secondary: System

**Trigger**: Admin enters search term or changes filter selection.

**Preconditions**:
- User must be in Speakers management section
- At least one speaker must exist

**Normal Flow**:
1. Admin navigates to Speakers section
2. Admin enters search term in search box
3. System filters speakers by name match
4. Admin selects active/inactive filter
5. System updates displayed speakers
6. Results shown in grid format

**Alternative Flows**:
- A1: No matches found
  - System displays "No speakers found" message
  - Admin can clear filters
- A2: Search while typing
  - System updates results in real-time
  - Debounced to prevent excessive queries

**Result**: Filtered list of speakers displayed based on search criteria.

**Extensions**:
- UC008: Edit Speaker Profile
- UC009: Deactivate Speaker

**KPIs and Monitoring**:
- Most searched speaker names
- Filter usage statistics
- Average search result count

---

### UC008: Edit Speaker Profile

**Short Description**: Admin updates existing speaker information.

**Actors**:
- Primary: Event Administrator
- Secondary: System

**Trigger**: Admin clicks on speaker card or edit button.

**Preconditions**:
- Speaker must exist in system
- User must have admin role

**Normal Flow**:
1. Admin locates speaker (via search or browse)
2. Admin clicks on speaker to edit
3. System displays edit form with current data
4. Admin modifies desired fields
5. Admin saves changes
6. System validates data
7. System updates speaker profile
8. System displays success notification

**Alternative Flows**:
- A1: Name changed to duplicate
  - System prevents save
  - Admin must choose unique name
- A2: Speaker assigned to upcoming events
  - System warns about impact
  - Admin confirms or cancels

**Result**: Speaker profile updated with new information.

**Extensions**:
- UC009: Deactivate Speaker

**KPIs and Monitoring**:
- Edit frequency per speaker
- Common fields updated
- Time between edits

---

### UC009: Deactivate Speaker

**Short Description**: Admin soft-deletes a speaker by marking as inactive.

**Actors**:
- Primary: Event Administrator
- Secondary: System

**Trigger**: Admin clicks "Deactivate" button on speaker profile.

**Preconditions**:
- Speaker must be active
- User must have admin role

**Normal Flow**:
1. Admin locates speaker to deactivate
2. Admin clicks "Deactivate" button
3. System prompts for confirmation
4. Admin confirms deactivation
5. System marks speaker as inactive
6. Speaker hidden from active lists
7. System displays confirmation

**Alternative Flows**:
- A1: Speaker assigned to future events
  - System displays warning
  - Admin must reassign or cancel
- A2: Reactivation needed
  - Admin can reactivate via edit form
  - Speaker returns to active status

**Result**: Speaker marked inactive and hidden from active speaker lists.

**Extensions**:
- UC010: Reactivate Speaker

**KPIs and Monitoring**:
- Deactivation rate
- Reactivation frequency
- Average speaker lifetime

---

## Talk Management Use Cases

### UC011: Create Talk for Event

**Short Description**: Admin adds a new talk to an event draft.

**Actors**:
- Primary: Event Administrator
- Secondary: System

**Trigger**: Admin clicks "Add Talk" in event edit view.

**Preconditions**:
- Event must exist in DRAFT or READY_TO_PUBLISH status
- User must have admin role

**Normal Flow**:
1. Admin edits event draft
2. Admin clicks "Add Talk" button
3. System displays talk creation form
4. Admin enters talk details:
   - Title (required)
   - Description
   - Duration in minutes
   - Talk order/position
5. Admin selects speaker(s) from list
6. Admin saves talk
7. System adds talk to event
8. System updates event's talk list

**Alternative Flows**:
- A1: No speakers available
  - System prompts to create speaker first
  - Admin creates speaker (UC006)
- A2: Duplicate talk title
  - System allows (talks can have same title)
  - Admin can proceed

**Result**: New talk added to event with assigned speakers.

**Extensions**:
- UC012: Assign Speakers to Talk
- UC013: Reorder Talks

**KPIs and Monitoring**:
- Average talks per event
- Talk duration distribution
- Speaker assignment rate

---

### UC012: Assign Speakers to Talk

**Short Description**: Admin assigns one or more speakers to a talk.

**Actors**:
- Primary: Event Administrator
- Secondary: System

**Trigger**: Admin selects speakers in talk edit form.

**Preconditions**:
- Talk must exist
- At least one active speaker must exist

**Normal Flow**:
1. Admin edits talk details
2. Admin clicks speaker selection field
3. System displays list of active speakers
4. Admin selects one or more speakers
5. Admin saves talk
6. System updates speaker assignments
7. System displays updated talk info

**Alternative Flows**:
- A1: Speaker already assigned
  - System shows as selected
  - Admin can deselect to remove
- A2: Multiple speakers selected
  - System supports multiple assignments
  - All speakers linked to talk

**Result**: Selected speakers assigned to the talk.

**Extensions**:
- UC006: Create Speaker (if needed)

**KPIs and Monitoring**:
- Single vs multiple speaker talks
- Most assigned speakers
- Unassigned talk rate

---

### UC013: Reorder Talks

**Short Description**: Admin changes the order of talks within an event.

**Actors**:
- Primary: Event Administrator
- Secondary: System

**Trigger**: Admin drags talk to new position or changes order number.

**Preconditions**:
- Event must have multiple talks
- Event must be editable

**Normal Flow**:
1. Admin views event talks list
2. Admin drags talk to new position
3. System updates visual order
4. Admin saves event
5. System persists new talk order
6. System regenerates agenda

**Alternative Flows**:
- A1: Manual order number entry
  - Admin types order number
  - System reorders based on numbers
- A2: Order conflict
  - System auto-adjusts other talks
  - Maintains sequential ordering

**Result**: Talks reordered with updated agenda sequence.

**Extensions**:
- UC005: Publish Event (with new order)

**KPIs and Monitoring**:
- Reorder frequency
- Average position changes
- Final order patterns

---

## Raffle Management Use Cases

### UC014: Create Raffle for Event

**Short Description**: Admin creates a raffle associated with an event.

**Actors**:
- Primary: Raffle Administrator
- Secondary: System

**Trigger**: Admin navigates to raffle section for an event.

**Preconditions**:
- Event must exist and be published
- No active raffle for the event

**Normal Flow**:
1. Admin navigates to Raffles section
2. Admin selects event for raffle
3. System creates raffle structure
4. Admin configures raffle settings:
   - Enable/disable prizes
   - Set participant requirements
5. System initializes raffle
6. System displays raffle dashboard

**Alternative Flows**:
- A1: Raffle already exists
  - System loads existing raffle
  - Admin can modify settings
- A2: Event not published
  - System prevents raffle creation
  - Admin must publish event first

**Result**: Raffle created and ready for participant import.

**Extensions**:
- UC015: Import Participants
- UC017: Add Prizes to Raffle

**KPIs and Monitoring**:
- Raffle creation rate
- Time from event to raffle
- Configuration choices

---

### UC015: Import Participants from Meetup

**Short Description**: Admin imports event RSVPs from Meetup as raffle participants.

**Actors**:
- Primary: Raffle Administrator
- Secondary: Meetup API, System

**Trigger**: Admin clicks "Sync from Meetup" button.

**Preconditions**:
- Raffle must exist for event
- Event must have Meetup ID
- Valid Meetup API connection

**Normal Flow**:
1. Admin opens raffle management
2. Admin clicks "Sync from Meetup"
3. System fetches RSVPs from Meetup API
4. System creates/updates participants
5. System marks RSVP status
6. System displays import summary
7. Admin reviews participant list

**Alternative Flows**:
- A1: Meetup API error
  - System displays error message
  - Existing participants unchanged
  - Admin can retry
- A2: Duplicate participants
  - System updates existing records
  - Maintains local modifications

**Result**: Meetup RSVPs imported as raffle participants with status tracked.

**Extensions**:
- UC016: Import Participants from CSV
- UC020: Mark Attendance

**KPIs and Monitoring**:
- Import success rate
- Average participants per import
- RSVP to attendance rate

---

### UC016: Import Participants from CSV

**Short Description**: Admin imports participants from a CSV file.

**Actors**:
- Primary: Raffle Administrator
- Secondary: System

**Trigger**: Admin clicks "Import from CSV" button.

**Preconditions**:
- Raffle must exist
- CSV must have required columns (name, email)

**Normal Flow**:
1. Admin clicks "Import from CSV"
2. System displays file upload dialog
3. Admin selects CSV file
4. System validates file format
5. System previews import data
6. Admin confirms import
7. System creates participants
8. System displays import results

**Alternative Flows**:
- A1: Invalid CSV format
  - System displays format errors
  - Shows required columns
  - Admin fixes and re-uploads
- A2: Duplicate emails
  - System prompts for action
  - Admin chooses skip or update

**Result**: Participants imported from CSV with validation results shown.

**Extensions**:
- UC020: Mark Attendance

**KPIs and Monitoring**:
- CSV import usage rate
- Average import size
- Validation error rate

---

### UC017: Create Prize Template

**Short Description**: Admin creates a reusable prize template.

**Actors**:
- Primary: Event Administrator
- Secondary: System

**Trigger**: Admin clicks "Create Template" in Prize Templates view.

**Preconditions**:
- User must have admin role
- User in Prize Templates section

**Normal Flow**:
1. Admin navigates to Prize Templates
2. Admin clicks "Create Template"
3. System displays template form
4. Admin enters template details:
   - Name (required)
   - Description
   - Sponsor
   - Value
   - Category
5. Admin saves template
6. System creates reusable template
7. System displays in template list

**Alternative Flows**:
- A1: Duplicate template name
  - System allows (templates can share names)
  - Admin can differentiate by sponsor

**Result**: Prize template created for reuse across raffles.

**Extensions**:
- UC018: Create Prize from Template

**KPIs and Monitoring**:
- Template creation rate
- Template reuse frequency
- Most popular templates

---

### UC018: Add Prize to Raffle

**Short Description**: Admin adds a prize to the current raffle.

**Actors**:
- Primary: Raffle Administrator
- Secondary: System

**Trigger**: Admin clicks "Add Prize" in raffle management.

**Preconditions**:
- Active raffle must exist
- Prizes must be enabled for raffle

**Normal Flow**:
1. Admin opens raffle prize management
2. Admin clicks "Add Prize"
3. System displays prize options:
   - Create from template
   - Create custom prize
4. Admin selects option and enters details:
   - Name
   - Description
   - Voucher code
   - Validity period
5. Admin saves prize
6. System adds prize to raffle pool
7. Prize appears in available prizes

**Alternative Flows**:
- A1: Create from template
  - System pre-fills from template
  - Admin can modify details
- A2: No templates available
  - Only custom option shown
  - Admin enters all details

**Result**: Prize added to raffle pool and available for drawing.

**Extensions**:
- UC019: Run Prize Draw

**KPIs and Monitoring**:
- Prizes per raffle
- Template vs custom ratio
- Prize category distribution

---

### UC019: Run Spin Wheel Raffle

**Short Description**: Admin conducts live raffle using animated spin wheel.

**Actors**:
- Primary: Raffle Administrator
- Secondary: System, Audience

**Trigger**: Admin clicks "Start Raffle" button.

**Preconditions**:
- Raffle has eligible participants
- At least one prize available
- Participants marked as attended

**Normal Flow**:
1. Admin opens spin wheel view
2. Admin selects prize to raffle
3. System displays eligible participants
4. Admin clicks "Spin" button
5. System animates wheel spin
6. System randomly selects winner
7. Wheel stops on winner
8. System plays celebration animation
9. Admin confirms winner accepts
10. System marks prize as awarded
11. System marks participant as winner

**Alternative Flows**:
- A1: Winner declines prize
  - Admin marks as declined
  - Can re-spin for same prize
- A2: Winner not present
  - Admin marks as no-show
  - Must re-spin
- A3: No eligible participants
  - System shows warning
  - Admin must check attendance

**Result**: Prize awarded to randomly selected eligible participant.

**Extensions**:
- UC020: Handle Winner Response

**KPIs and Monitoring**:
- Prize acceptance rate
- Average spins per prize
- Time per raffle draw

---

### UC020: Mark Participant Attendance

**Short Description**: Admin marks participants as attended or no-show.

**Actors**:
- Primary: Event Administrator
- Secondary: System

**Trigger**: Admin reviews participant during check-in.

**Preconditions**:
- Event has started
- Participants imported

**Normal Flow**:
1. Admin opens participant list
2. Admin locates participant (search/scan)
3. Admin marks as "Attended"
4. System updates attendance status
5. Participant becomes raffle-eligible
6. System updates attendance count

**Alternative Flows**:
- A1: Mark as no-show
  - System marks not attended
  - Participant not eligible for raffle
- A2: Bulk attendance update
  - Admin selects multiple
  - Updates all at once
- A3: Privacy mode enabled
  - Names/emails hidden
  - Admin uses ID only

**Result**: Participant attendance status updated for raffle eligibility.

**Extensions**:
- UC019: Run Raffle (with eligible participants)

**KPIs and Monitoring**:
- Attendance rate
- Check-in time
- No-show rate

---

## Member Management Use Cases

### UC021: Search Members

**Short Description**: Admin searches for members in the system.

**Actors**:
- Primary: Event Administrator
- Secondary: System

**Trigger**: Admin enters search criteria.

**Preconditions**:
- User must have admin role
- Members exist in system

**Normal Flow**:
1. Admin navigates to Members section
2. Admin enters search criteria:
   - Name
   - Email
   - Member ID
3. System searches matching members
4. System displays paginated results
5. Admin can view member details

**Alternative Flows**:
- A1: No results found
  - System shows empty state
  - Suggests checking criteria
- A2: Too many results
  - System paginates
  - Shows total count

**Result**: Filtered list of members displayed.

**Extensions**:
- UC022: View Member Details

**KPIs and Monitoring**:
- Search frequency
- Common search terms
- Result click-through rate

---

## Enhanced Features Use Cases

### UC023: Add Resource Links to Talks

**Short Description**: Admin adds resource links (slides, source code, video) to talks for attendee access.

**Actors**:
- Primary: Event Administrator
- Secondary: System

**Trigger**: Admin edits a talk to add resource links.

**Preconditions**:
- Talk must exist
- User must have admin role
- Event can be in any status

**Normal Flow**:
1. Admin navigates to event detail view
2. Admin goes to "Talks & Speakers" tab
3. Admin clicks edit on a specific talk
4. Admin enters resource URLs:
   - Slides URL (optional)
   - Source Code URL (optional)
   - Video URL (optional)
5. Admin saves talk
6. System validates URLs format
7. System updates talk with resource links
8. Links become visible in public event view

**Alternative Flows**:
- A1: Invalid URL format
  - System shows validation error
  - Admin corrects URL format
- A2: Adding links after event
  - Links can be added even after event has occurred
  - Useful for post-event resources

**Result**: Resource links stored and accessible to event attendees.

**Extensions**:
- UC024: View Event Details (public)

**KPIs and Monitoring**:
- Resource link coverage (% of talks with resources)
- Click-through rate on resource links
- Most popular resource types

---

### UC024: View Public Event Details

**Short Description**: Public users view detailed event information including talks, speakers, and resources.

**Actors**:
- Primary: Event Attendee / Public User
- Secondary: System

**Trigger**: User clicks on an event from the events list.

**Preconditions**:
- Event must be published
- No authentication required

**Normal Flow**:
1. User navigates to events page
2. User clicks on event tile
3. System displays event detail page:
   - Event title and description
   - Date, time, and venue
   - Talk list with descriptions
   - Speaker information with social links
   - Resource links for each talk
4. User can click resource links to access:
   - Presentation slides
   - Source code repositories
   - Video recordings
5. User can click speaker social links

**Alternative Flows**:
- A1: Event not found
  - System displays error message
  - Offers link back to events list
- A2: No talks available
  - System displays event info without talks section

**Result**: Public users can access comprehensive event information.

**Extensions**:
- UC025: Navigate to Speaker Social Profiles

**KPIs and Monitoring**:
- Page views per event
- Resource link clicks
- Average time on page
- Social link engagement

---

### UC025: Manage Speaker Social Links

**Short Description**: Admin adds and manages social media links for speakers.

**Actors**:
- Primary: Event Administrator
- Secondary: System

**Trigger**: Admin edits speaker profile.

**Preconditions**:
- Speaker must exist
- User must have admin role

**Normal Flow**:
1. Admin navigates to Speakers section
2. Admin clicks on speaker to edit
3. Admin enters social links:
   - LinkedIn URL
   - Twitter handle
   - GitHub username
   - Personal website URL
4. Admin saves speaker profile
5. System validates URL formats
6. System updates speaker with social links
7. Links appear in public event views

**Alternative Flows**:
- A1: Invalid URL format
  - System shows validation error
  - Admin corrects format
- A2: Partial information
  - Admin can save with only some links filled
  - Empty fields are ignored in display

**Result**: Speaker social links stored and displayed in public views.

**Extensions**:
- UC024: View Public Event Details

**KPIs and Monitoring**:
- Speaker profile completeness
- Social link click rates
- Most popular social platforms

---

### UC026: Manage Participant Attendance

**Short Description**: Admin manages participant attendance status with comprehensive list view.

**Actors**:
- Primary: Event Administrator
- Secondary: System

**Trigger**: Admin opens participant management during/after event.

**Preconditions**:
- Event must have participants
- User must have admin role

**Normal Flow**:
1. Admin navigates to event detail
2. Admin clicks "Participants" tab
3. System displays participant grid:
   - Name and email (with privacy mode)
   - RSVP status
   - Attendance status
   - Source (Meetup/CSV)
   - Prize winner indicator
4. Admin marks attendance:
   - Individual: Click action buttons
   - Bulk: Select multiple and update
5. System updates attendance status
6. Participants marked as attended become raffle-eligible

**Alternative Flows**:
- A1: Privacy mode enabled
  - Names/emails are obfuscated
  - Admin can still manage attendance
- A2: Bulk operations
  - Select all/deselect all
  - Update multiple participants at once

**Result**: Accurate attendance tracking for raffle eligibility.

**Extensions**:
- UC019: Run Prize Draw (only attended participants)

**KPIs and Monitoring**:
- Attendance rate (attended/RSVP yes)
- Check-in time distribution
- No-show rate

---

### UC027: Create Prize from Template

**Short Description**: Admin creates prizes using predefined templates with full management capabilities.

**Actors**:
- Primary: Raffle Administrator
- Secondary: System

**Trigger**: Admin clicks "Add Prize" and selects template option.

**Preconditions**:
- Raffle must exist
- Prize templates must be defined
- User must have admin role

**Normal Flow**:
1. Admin opens prize management
2. Admin clicks "Add Prize"
3. System shows options:
   - Create from template
   - Create custom prize
4. Admin selects "Create from template"
5. System displays available templates
6. Admin selects template
7. Admin optionally adds:
   - Voucher code
   - Validity date
8. System creates prize from template
9. Prize appears in management grid

**Alternative Flows**:
- A1: No templates available
  - System prompts to create templates first
  - Links to template management
- A2: Template selection preview
  - System shows template details before creation
  - Admin can change selection

**Result**: Prize created efficiently from template with customization.

**Extensions**:
- UC017: Create Prize Template
- UC019: Run Prize Draw

**KPIs and Monitoring**:
- Template usage rate
- Most used templates
- Custom vs template prize ratio

---

## Meetup Integration Use Cases

### UC022: Sync Event with Meetup

**Short Description**: Admin synchronizes local event data with Meetup.

**Actors**:
- Primary: Event Administrator
- Secondary: Meetup API, System

**Trigger**: Admin clicks "Sync with Meetup" or automatic schedule.

**Preconditions**:
- Event must be published
- Valid Meetup credentials
- Network connectivity

**Normal Flow**:
1. Admin clicks sync button
2. System fetches latest from Meetup
3. System compares with local data
4. System updates local information:
   - RSVP counts
   - Event details
   - New participants
5. System shows sync summary
6. System updates last sync timestamp

**Alternative Flows**:
- A1: Conflicts detected
  - System shows differences
  - Admin chooses version
- A2: API rate limit
  - System queues for later
  - Shows rate limit message

**Result**: Local event data synchronized with Meetup platform.

**Extensions**:
- UC015: Import Participants

**KPIs and Monitoring**:
- Sync frequency
- Conflict rate
- Data drift metrics
- API performance

---

## System-wide KPIs and Monitoring

### Application Health Metrics
- System uptime and availability
- Response time for critical operations
- Database query performance
- API integration success rates

### Business Metrics
- Events created per month
- Average attendance rate
- Prize distribution rate
- Member growth rate
- Speaker engagement metrics

### User Experience Metrics
- Feature usage statistics
- Error rates by use case
- Time to complete tasks
- User session duration

### Monitoring Tools
- Application performance monitoring (APM)
- Error tracking and logging
- API monitoring for Meetup integration
- Database performance metrics
- User behavior analytics

---

## Use Case Dependencies

### Critical Paths
1. **Event Creation Flow**: UC001 → UC011 → UC012 → UC004 → UC005
2. **Raffle Execution Flow**: UC014 → UC015/UC016 → UC017/UC027 → UC018 → UC026 → UC020 → UC019
3. **Speaker Management Flow**: UC006 → UC025 → UC007 → UC008 → UC012
4. **Enhanced Event Flow**: UC023 → UC024
5. **Participant Management Flow**: UC015/UC016 → UC026 → UC019

### Integration Points
- Meetup API: UC002, UC005, UC015, UC022
- Authentication: All admin use cases
- Database: All CRUD operations

This comprehensive use case documentation provides a complete overview of the JUG Vienna Raffle application's functionality, serving as a reference for development, testing, and user training.