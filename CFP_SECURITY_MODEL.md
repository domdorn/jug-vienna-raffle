# CFP System Security Model

## Overview

The Call for Papers system uses Keycloak for authentication and authorization, with three distinct user roles:

1. **Anonymous Users** - Can register as speakers
2. **SPEAKER Role** - Can manage their own proposals
3. **ADMIN Role** - Can manage all proposals and the CFP system

## Authentication Flow

### 1. Speaker Registration (Anonymous)
- Public registration at `/cfp/register`
- Email verification required
- Admin approval required
- No Keycloak account needed initially

### 2. Speaker Approval Process
1. Speaker registers via public form
2. Email verification sent
3. Admin reviews and approves registration
4. Upon approval:
   - Speaker record linked to Keycloak user (by email)
   - SPEAKER role assigned in Keycloak
   - Email sent with login instructions

### 3. Post-Approval Access
- Speakers log in via Keycloak OAuth2
- Automatic role-based routing:
  - SPEAKER role → Speaker Dashboard (`/cfp/dashboard`)
  - ADMIN role → Admin views + Speaker features

## Role-Based Access Control

### Public Access (No Authentication)
- `/cfp/register` - Speaker registration form
- `/cfp/verify-email` - Email verification
- `/cfp/registration-success` - Success page

### SPEAKER Role Access
- `/cfp/dashboard/**` - Speaker dashboard
- `/cfp/proposals/**` - View/edit own proposals
- `/cfp/submit/**` - Submit new proposals
- All public pages

### ADMIN Role Access
- `/admin/**` - All admin pages
- `/admin/cfp-proposals/**` - CFP proposal grid
- All SPEAKER role pages
- All public pages

## Implementation Details

### Security Configuration
```java
// SecurityConfiguration.java
http.authorizeHttpRequests(auth -> auth
    .requestMatchers("/cfp/register", "/cfp/verify-email").permitAll()
    .requestMatchers("/admin/**").hasRole("ADMIN")
    .requestMatchers("/cfp/dashboard/**", "/cfp/proposals/**").hasAnyRole("SPEAKER", "ADMIN")
    .requestMatchers("/**").authenticated()
);
```

### Security Annotations
```java
@RequiresAdmin    // For admin-only views
@RequiresSpeaker  // For speaker views (includes admin access)
@AnonymousAllowed // For public views
```

### Keycloak Integration
- Realm roles extracted from `realm_access.roles` claim
- Roles prefixed with `ROLE_` by Spring Security
- User info stored in `KeycloakUser` object

## User Journey

### New Speaker
1. Register at `/cfp/register` (public)
2. Verify email
3. Wait for admin approval
4. Receive Keycloak account details
5. Login → Speaker Dashboard
6. Submit proposals

### Existing Keycloak User (wants to be speaker)
1. Register at `/cfp/register` with Keycloak email
2. Verify email
3. Admin approves → SPEAKER role added
4. Login → Speaker Dashboard

### Admin User
1. Login with ADMIN role
2. Access admin pages
3. Review/approve speaker registrations
4. Manage proposals and events

## Database Relationships

```
cfp_speaker_registration
├── email (matches Keycloak user email)
├── approved (boolean)
└── speaker_id (links to main speaker table when approved)

Keycloak User
├── email
├── roles: [SPEAKER, ADMIN, etc.]
└── other OAuth2 claims
```

## Benefits of This Approach

1. **Separation of Concerns**: Registration separate from authentication
2. **Approval Workflow**: Admins control who becomes a speaker
3. **Single Sign-On**: One Keycloak account for all roles
4. **Flexible Roles**: Users can have multiple roles
5. **Email as Key**: Links CFP registration to Keycloak account

## Future Enhancements

1. **Automatic Role Assignment**: API to add SPEAKER role in Keycloak upon approval
2. **Self-Service**: Allow existing Keycloak users to request speaker access
3. **Role Expiration**: Time-limited speaker roles
4. **Fine-grained Permissions**: Per-event speaker permissions