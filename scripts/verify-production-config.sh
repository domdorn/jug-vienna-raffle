#!/bin/bash
# Production Configuration Verification Script
# Ensures debug views are properly disabled for production deployment

set -e

echo "=== Production Configuration Verification ==="
echo ""

ERRORS=0

# Check 1: Verify app.debug.auth-view-enabled is false in application.properties
echo "Checking main application.properties..."
if grep -q "^app.debug.auth-view-enabled=false" src/main/resources/application.properties; then
    echo "✅ app.debug.auth-view-enabled is set to false"
elif grep -q "^app.debug.auth-view-enabled=true" src/main/resources/application.properties; then
    echo "❌ ERROR: app.debug.auth-view-enabled is set to true in application.properties"
    ERRORS=$((ERRORS + 1))
elif grep -q "^app.debug.auth-view-enabled" src/main/resources/application.properties; then
    echo "⚠️  WARNING: app.debug.auth-view-enabled has unexpected value in application.properties"
    grep "^app.debug.auth-view-enabled" src/main/resources/application.properties
    ERRORS=$((ERRORS + 1))
else
    echo "⚠️  WARNING: app.debug.auth-view-enabled not found in application.properties (will default to false)"
fi

echo ""

# Check 2: Verify local/dev profiles are not in production config
echo "Checking for development profile configurations..."
if [ -f "src/main/resources/application-local.properties" ]; then
    if grep -q "^app.debug.auth-view-enabled=true" src/main/resources/application-local.properties; then
        echo "✅ Local profile correctly enables debug view (this profile should not be active in production)"
    fi
fi

if [ -f "src/main/resources/application-dev.properties" ]; then
    if grep -q "^app.debug.auth-view-enabled=true" src/main/resources/application-dev.properties; then
        echo "✅ Dev profile correctly enables debug view (this profile should not be active in production)"
    fi
fi

echo ""

# Check 3: Environment variable check (if running)
echo "Checking environment variables..."
if [ ! -z "$APP_DEBUG_AUTH_VIEW_ENABLED" ]; then
    if [ "$APP_DEBUG_AUTH_VIEW_ENABLED" = "true" ]; then
        echo "❌ ERROR: APP_DEBUG_AUTH_VIEW_ENABLED environment variable is set to true"
        ERRORS=$((ERRORS + 1))
    else
        echo "✅ APP_DEBUG_AUTH_VIEW_ENABLED environment variable is set to: $APP_DEBUG_AUTH_VIEW_ENABLED"
    fi
else
    echo "✅ APP_DEBUG_AUTH_VIEW_ENABLED environment variable is not set (will use application.properties default)"
fi

echo ""

# Check 4: Spring profiles check (if SPRING_PROFILES_ACTIVE is set)
echo "Checking active Spring profiles..."
if [ ! -z "$SPRING_PROFILES_ACTIVE" ]; then
    if echo "$SPRING_PROFILES_ACTIVE" | grep -qE "(local|dev)"; then
        echo "⚠️  WARNING: Development profile detected: $SPRING_PROFILES_ACTIVE"
        echo "   This should NOT be active in production!"
        ERRORS=$((ERRORS + 1))
    else
        echo "✅ Active profiles: $SPRING_PROFILES_ACTIVE"
    fi
else
    echo "✅ SPRING_PROFILES_ACTIVE not set (will use default profile)"
fi

echo ""
echo "=== Verification Summary ==="

if [ $ERRORS -eq 0 ]; then
    echo "✅ All checks passed! Configuration appears safe for production deployment."
    exit 0
else
    echo "❌ $ERRORS error(s) detected! Review configuration before deploying to production."
    echo ""
    echo "Remediation steps:"
    echo "1. Ensure app.debug.auth-view-enabled=false in src/main/resources/application.properties"
    echo "2. Do not set APP_DEBUG_AUTH_VIEW_ENABLED=true in production environment"
    echo "3. Do not activate 'local' or 'dev' Spring profiles in production"
    echo "4. Review docs/DEBUG_VIEWS.md for additional security guidance"
    exit 1
fi
