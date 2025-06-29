# Keycloak Meetup IDP Integration Summary

## What Was Implemented

1. **Role Constants Updated**
   - Added missing role constants to `RoleConstants.java`:
     - `ROLE_SPEAKER` - For speakers who can submit talk proposals
     - `ROLE_MODERATOR` - For Meetup co-organizers
     - `ROLE_MEMBER` - For Meetup group members

2. **Documentation Created**
   - `KEYCLOAK_MEETUP_ROLE_MAPPING.md` - Complete configuration guide
   - `keycloak-realm-roles-example.json` - Example Keycloak realm configuration

3. **Existing Infrastructure Analysis**
   - The Keycloak Meetup IDP already has a built-in `MeetupRoleMapper` that can map Meetup roles to Keycloak realm roles
   - Spring Security already extracts roles from Keycloak's `realm_access.roles` claim
   - The application supports role-based access control through URL patterns and annotations

## How It Works

1. **Authentication Flow**:
   - User logs in via Meetup OAuth2
   - Meetup IDP fetches user's group membership and role from Meetup API
   - MeetupRoleMapper assigns Keycloak realm roles based on Meetup role
   - Spring Security extracts these roles from the JWT token
   - Application enforces authorization based on roles

2. **Role Mapping**:
   ```
   Meetup Role → Keycloak Role → Application Role
   ORGANIZER → ADMIN → Full admin access
   COORGANIZER → MODERATOR → Elevated permissions
   ASST_ORGANIZER → MODERATOR → Elevated permissions
   EVENT_ORGANIZER → MODERATOR → Elevated permissions
   MEMBER → MEMBER → Group member access
   NON_MEMBER → USER → Basic authenticated access
   (all users) → USER → Default role
   ```

3. **Role Hierarchy**:
   - ADMIN includes all permissions
   - MODERATOR includes MEMBER permissions
   - MEMBER includes USER permissions
   - USER is the base authenticated role

## Configuration Steps

1. **In Keycloak Admin Console**:
   - Create realm roles: ADMIN, MODERATOR, MEMBER, USER
   - Configure Meetup Identity Provider with your OAuth credentials
   - Set up the Meetup Role Mapper with appropriate role mappings
   - Add USER as a default role for all users

2. **In Application**:
   - Roles are already configured in Spring Security
   - No code changes needed for basic role support
   - UI already shows/hides navigation based on authentication

## Next Steps

1. **Test Role Assignment** - Verify that different Meetup membership types get correct roles
2. **Update UI Navigation** - Add MODERATOR-specific features if needed
3. **Document SPEAKER Role Assignment** - Define how users get the SPEAKER role (manual assignment or automatic when creating speaker profile)

## Security Considerations

- All role assignments happen in Keycloak, not in the application
- Roles are signed in the JWT token, preventing tampering
- The application trusts Keycloak as the source of truth for roles
- Role changes require re-authentication to take effect