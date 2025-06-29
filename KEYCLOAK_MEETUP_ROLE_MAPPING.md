# Keycloak Meetup IDP Role Mapping Configuration Guide

This guide explains how to configure the Keycloak Meetup Identity Provider to assign roles based on Meetup group membership.

## Role Mapping Requirements

The system should assign the following roles based on Meetup membership:

- **ADMIN** - Assigned to Meetup group organizers
- **MODERATOR** - Assigned to Meetup co-organizers
- **MEMBER** - Assigned to members of the Meetup group
- **USER** - Assigned to any registered Meetup user (including non-members)

## Configuration Steps

### 1. Configure Meetup Identity Provider

In Keycloak Admin Console:

1. Navigate to your realm
2. Go to Identity Providers → Meetup OAuth2
3. Set the following:
   - **Client ID**: Your Meetup OAuth app client ID
   - **Client Secret**: Your Meetup OAuth app client secret
   - **Allowed Group URL Name**: Your Meetup group's URL name (e.g., "Java-Vienna")
   - **Store tokens**: ON (required for API proxy functionality)

### 2. Create Keycloak Realm Roles

Create the following realm roles if they don't exist:

1. Go to Realm Roles → Create Role
2. Create these roles:
   - `ADMIN`
   - `MODERATOR`
   - `MEMBER`
   - `USER`

### 3. Configure Meetup Role Mapper

The Meetup IDP includes a built-in role mapper that needs to be configured:

1. Go to Identity Providers → Meetup OAuth2 → Mappers
2. Create a new mapper (if not already present):
   - **Name**: Meetup Role Mapper
   - **Mapper Type**: Meetup Role Mapper
   - **Sync Mode Override**: IMPORT

3. Configure the role mappings:
   - **Member Role Name**: MEMBER
   - **Organizer Role Name**: ADMIN
   - **Co-organizer Role Name**: MODERATOR
   - **Assistant Organizer Role Name**: MODERATOR
   - **Event Organizer Role Name**: MODERATOR
   - **Leadership Role Name**: MODERATOR
   - **Non-member Role Name**: USER

### 4. Add Default Role for All Users

To ensure all authenticated users get the USER role:

1. Go to Realm Roles → USER
2. Navigate to the "Default Roles" tab
3. Add USER as a default role

Alternatively, create a default group:
1. Go to Groups → Create Group (name: "Default Users")
2. Go to the group's Role Mappings tab
3. Assign the USER role
4. Go to Realm Settings → User Registration → Default Groups
5. Add the "Default Users" group

### 5. Update Spring Security Configuration (if needed)

The current Spring Security configuration already extracts roles from Keycloak. However, to support the MODERATOR role, you may need to update:

```java
// Add to RoleConstants.java
public static final String ROLE_MODERATOR = "ROLE_MODERATOR";

// Update SecurityConfiguration.java for any MODERATOR-specific paths
.requestMatchers("/moderator/**").hasRole("MODERATOR")
```

## How It Works

1. User logs in via Meetup OAuth2
2. Meetup IDP fetches user's group membership and role
3. MeetupRoleMapper assigns Keycloak realm roles based on Meetup role:
   - ORGANIZER → ADMIN
   - COORGANIZER → MODERATOR
   - ASST_ORGANIZER → MODERATOR
   - EVENT_ORGANIZER → MODERATOR
   - MEMBER → MEMBER
   - NON_MEMBER → USER
4. All users additionally get the USER role as default
5. Spring Security extracts these roles from the JWT token
6. Application enforces authorization based on these roles

## Testing

To verify role assignment:

1. Log in with different Meetup accounts:
   - Organizer account → Should have ADMIN + USER roles
   - Co-organizer account → Should have MODERATOR + USER roles
   - Regular member → Should have MEMBER + USER roles
   - Non-member → Should have USER role only

2. Check JWT token contents:
   ```bash
   # Decode the access token to see realm_access.roles
   jwt decode <access_token>
   ```

3. Enable debug logging in Spring Security:
   ```properties
   logging.level.org.springframework.security=DEBUG
   ```

## Role Hierarchy

The application implements an implicit role hierarchy:
- ADMIN has all permissions
- MODERATOR has member permissions
- MEMBER has user permissions
- USER has basic authenticated access

This is enforced through Spring Security's `hasAnyRole` configurations.