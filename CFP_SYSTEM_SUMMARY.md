# Call for Papers (CFP) System - Implementation Summary

## Overview

I've created a comprehensive Call for Papers system that allows speakers to self-register and submit talk proposals for future events. The system includes both public-facing and admin interfaces.

## Key Features Implemented

### 1. Database Schema (V17_0__create_cfp_tables.sql)
- **cfp_speaker_registration**: Stores speaker registrations with email verification
- **cfp_event_date**: Manages potential event dates
- **cfp_proposal**: Stores talk proposals with all details
- **cfp_proposal_availability**: Tracks speaker availability for each date
- **cfp_proposal_scheduling**: Links proposals to actual events
- **cfp_proposal_review**: Allows multiple reviewers to rate proposals

### 2. Speaker Self-Registration
- **CfpRegistrationView**: Public registration form with:
  - Name, email, bio (required)
  - GitHub, LinkedIn, Twitter profiles
  - Profile picture URL
  - CAPTCHA verification for non-registered users
  - Email verification workflow

### 3. Security & Verification
- **SimpleCaptchaService**: Generates image-based CAPTCHA challenges
- **Email verification**: Sends verification links to confirm email addresses
- **Registration tokens**: Secure token-based authentication

### 4. Admin Grid View
- **CfpProposalGridView**: Excel-like grid showing:
  - Talk title, speaker name, company
  - Proposal status (Submitted, Under Review, Accepted, Rejected)
  - Duration and notification requirements
  - Dynamic columns for each potential event date
  - Visual indicators for availability (✓, ✗, ?)
  - Highlighting for scheduled talks

### 5. Domain Models
- **CfpSpeakerRegistrationRecord**: Speaker registration data
- **CfpEventDateRecord**: Potential event dates
- **CfpProposalRecord**: Talk proposals with enums for type, difficulty, status
- **CfpProposalAvailabilityRecord**: Speaker availability per date

## Enhanced Features Added

1. **Flexible Talk Types**: Presentation, Workshop, Lightning Talk
2. **Difficulty Levels**: Beginner, Intermediate, Advanced
3. **Notification Preferences**: Speakers can specify how many days notice they need
4. **Review System**: Multiple reviewers can rate and comment on proposals
5. **Status Tracking**: Full workflow from submission to scheduling
6. **Email Notifications**: Automated emails for registration, verification, and scheduling

## Next Steps to Complete

### 1. Talk Proposal Submission Form
- Create form for registered speakers to submit proposals
- Include all fields from the database schema
- Allow selection of available dates

### 2. Event Date Management
- Admin interface to create/edit potential event dates
- Mark dates as confirmed when events are created
- Bulk operations for date management

### 3. Speaker Dashboard
- Login system for verified speakers
- View submitted proposals and their status
- Edit proposals and availability
- Withdraw proposals if needed

### 4. Admin Features
- Approve/reject speaker registrations
- Review and rate proposals
- Schedule talks for specific events
- Send notifications to speakers
- Export grid data to Excel/CSV

### 5. Integration Points
- Link approved CFP speakers to main speaker table
- Convert accepted proposals to actual talks
- Sync with existing event management

## Technical Architecture

The implementation follows the hexagonal architecture pattern:
- **Domain Models**: Immutable records in `domain.model.cfp`
- **Ports**: Interfaces for data access and external services
- **Use Cases**: Business logic in `usecase.cfp`
- **Adapters**: UI views, database adapters, email service
- **Security**: CAPTCHA service, email verification

## Migration Path

When a CFP proposal is accepted and scheduled:
1. Create/link speaker in the main `speaker` table
2. Create talk entry linked to the specific event
3. Maintain relationship to original proposal for tracking

This system provides a complete workflow for managing speaker submissions while maintaining flexibility for future enhancements.