# Debug Views Security Documentation

## Overview

This document describes the security controls for debug views in the JUG Vienna Raffle application, specifically the Authentication Debug View (`/debug/auth`).

## Authentication Debug View

**Path**: `/debug/auth`

**Purpose**: Displays comprehensive authentication and authorization information for the current user, including OAuth2 tokens, claims, roles, and Meetup integration details. This view is intended for development and troubleshooting purposes only.

### Security Controls

#### 1. Configuration-based Toggle

The view is controlled by the configuration property `app.debug.auth-view-enabled`:

- **Production (default)**: `false` - View is completely disabled and will not be registered as a route
- **Local development**: `true` - View is enabled for troubleshooting
- **Test environment**: `true` - View is enabled for testing

**Configuration files**:
- `src/main/resources/application.properties` - Default: `false`
- `src/main/resources/application-local.properties` - Override: `true`
- `src/test/resources/application-test.yml` - Override: `true`

#### 2. Role-based Access Control

The view is annotated with `@RolesAllowed("ADMIN")`, restricting access to users with the `ADMIN` role only. Non-admin users will receive a 403 Forbidden response.

#### 3. Conditional Bean Registration

The view uses `@ConditionalOnProperty` to ensure it is only registered as a Spring bean when explicitly enabled. When disabled, the route will not exist at all, preventing any access attempts.

#### 4. Warning Banner

When enabled, the view displays a prominent warning banner indicating:
- This is a debug view not intended for production use
- The current active Spring profiles
- Access is being logged for audit purposes

#### 5. Audit Logging

Every access to the debug view is logged with the `AUDIT` marker, including:
- Username of the accessing user
- Active Spring profiles
- Remote IP address

Example audit log entry:
```
[AUDIT] Auth debug view accessed by user='admin@example.com' with profiles=[local] from IP=127.0.0.1
```

### Deployment Recommendations

#### Production Deployment

**Critical**: Ensure `app.debug.auth-view-enabled=false` in production configuration.

To verify:
```bash
# Check application configuration
grep "app.debug.auth-view-enabled" src/main/resources/application.properties

# Verify the setting is false or not present (defaults to false)
# Expected output: app.debug.auth-view-enabled=false
```

#### Kubernetes/Cloud Deployments

Use environment variables or ConfigMaps to explicitly set:
```yaml
env:
  - name: APP_DEBUG_AUTH_VIEW_ENABLED
    value: "false"
```

#### Docker Deployments

Set the environment variable in your Docker run command or docker-compose:
```bash
docker run -e APP_DEBUG_AUTH_VIEW_ENABLED=false ...
```

### Verification Script

Run the provided verification script to ensure debug views are properly disabled:
```bash
./scripts/verify-production-config.sh
```

This script checks:
1. `app.debug.auth-view-enabled` is set to `false` in application.properties
2. No environment variables are overriding the setting to `true`
3. The application does not have `local` or `dev` profiles active

### Testing

A dedicated test class `AuthDebugViewToggleTest` verifies:
- View is accessible when enabled
- View returns 404 when disabled via configuration
- Only ADMIN users can access the view
- Audit logging is triggered on access

### Sensitive Data Exposure

The debug view exposes the following sensitive information:
- OAuth2 ID tokens and claims
- User email addresses and identifiers
- Session states and token expiration times
- Meetup.com integration details
- All custom claims from the identity provider

**This information should never be exposed in production environments.**

### Incident Response

If the debug view is accidentally exposed in production:

1. **Immediate**: Set `app.debug.auth-view-enabled=false` and redeploy
2. **Review**: Check audit logs for unauthorized access attempts
3. **Rotate**: Consider rotating OAuth2 client secrets if tokens were potentially exposed
4. **Document**: Record the incident and update deployment procedures to prevent recurrence

### Related Security Controls

- `SECURITY_TODO.md` - Additional security hardening tasks
- Spring Security configuration in `SecurityConfiguration.java`
- OAuth2 configuration in `application.properties`

### Questions or Concerns

For security questions related to debug views, contact the development team or open a security ticket.
