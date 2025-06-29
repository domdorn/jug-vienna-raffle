# CFP System Security Model (Updated)

## Overview

The Call for Papers system allows any authenticated user to create a speaker profile and submit talk proposals. This is a simplified approach that removes the need for separate speaker registration and approval.

## User Roles

1. **USER Role** - Any authenticated user can:
   - Create/edit their speaker profile
   - Submit and manage their talk proposals
   - View their dashboard

2. **ADMIN Role** - Can do everything a USER can, plus:
   - View all proposals
   - Review and manage proposals
   - Manage event dates
   - Export data

## User Journey

### New User Flow
1. User logs in with Keycloak (gets USER role automatically)
2. Navigates to CFP section
3. Creates speaker profile (one-time setup)
4. Submits talk proposals
5. Manages proposals through dashboard

### Returning User Flow
1. User logs in
2. Goes directly to CFP dashboard
3. Can edit profile or submit new proposals

## Key Changes from V1

1. **No Registration/Approval**: Users don't need to register as speakers separately
2. **Immediate Access**: Any authenticated user can create a speaker profile
3. **One Profile Per User**: Each user ID can have exactly one speaker profile
4. **Simplified Roles**: Just USER and ADMIN (no separate SPEAKER role needed)

## Database Structure

```
cfp_speaker_profile
├── user_id (unique) - Links to Keycloak user
├── name
├── email
├── bio
├── social profiles
└── speaker_id (optional) - Links to main speaker table if promoted

cfp_proposal
├── cfp_speaker_profile_id
├── proposal details
└── status
```

## Security Configuration

```java
// All CFP routes require authentication
@RolesAllowed({"USER", "ADMIN"})
public class CfpSpeakerProfileView { }

@RolesAllowed({"USER", "ADMIN"})
public class CfpDashboardView { }

@RolesAllowed({"USER", "ADMIN"})
public class CfpProposalSubmissionView { }

@RequiresAdmin
public class CfpProposalGridView { }
```

## Benefits

1. **Lower Barrier**: No approval needed to start submitting proposals
2. **Simpler UX**: Users can start immediately after login
3. **Less Admin Work**: No speaker approval queue
4. **Flexibility**: Admins can still review proposals before accepting