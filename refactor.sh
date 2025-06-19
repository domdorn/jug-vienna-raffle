#!/bin/bash

# Hexagonal Architecture Refactoring Script
# This script moves files to their appropriate Maven modules while preserving git history

echo "Starting hexagonal architecture refactoring..."

# Create package directories in each module
mkdir -p model/src/main/java/com/dominikdorn/javavienna/portal
mkdir -p model/src/test/java/com/dominikdorn/javavienna/portal

mkdir -p application/src/main/java/com/dominikdorn/javavienna/portal
mkdir -p application/src/test/java/com/dominikdorn/javavienna/portal

mkdir -p adapter/src/main/java/com/dominikdorn/javavienna/portal
mkdir -p adapter/src/test/java/com/dominikdorn/javavienna/portal

mkdir -p bootstrap/src/main/java/com/dominikdorn/javavienna/portal
mkdir -p bootstrap/src/test/java/com/dominikdorn/javavienna/portal

# Move domain to model module (entire domain directory)
echo "Moving domain..."
git mv src/main/java/com/dominikdorn/javavienna/portal/domain model/src/main/java/com/dominikdorn/javavienna/portal/
git mv src/test/java/com/dominikdorn/javavienna/portal/domain model/src/test/java/com/dominikdorn/javavienna/portal/

# Move ports to application module
echo "Moving ports..."
git mv src/main/java/com/dominikdorn/javavienna/portal/port application/src/main/java/com/dominikdorn/javavienna/portal/

# Move application services to application module
echo "Moving application services..."
git mv src/main/java/com/dominikdorn/javavienna/portal/application application/src/main/java/com/dominikdorn/javavienna/portal/
git mv src/test/java/com/dominikdorn/javavienna/portal/application application/src/test/java/com/dominikdorn/javavienna/portal/

# Move adapters to adapter module
echo "Moving adapters..."
git mv src/main/java/com/dominikdorn/javavienna/portal/adapter adapter/src/main/java/com/dominikdorn/javavienna/portal/
git mv src/test/java/com/dominikdorn/javavienna/portal/adapter adapter/src/test/java/com/dominikdorn/javavienna/portal/

# Move security to adapter module (it's an infrastructure concern)
echo "Moving security..."
git mv src/main/java/com/dominikdorn/javavienna/portal/security adapter/src/main/java/com/dominikdorn/javavienna/portal/

# Move common to adapter module (exception handling is often adapter-specific)
echo "Moving common utilities..."
git mv src/main/java/com/dominikdorn/javavienna/portal/common adapter/src/main/java/com/dominikdorn/javavienna/portal/

# Move services directory to adapter module (legacy structure)
echo "Moving services directory..."
git mv src/main/java/com/dominikdorn/javavienna/portal/services adapter/src/main/java/com/dominikdorn/javavienna/portal/
git mv src/test/java/com/dominikdorn/javavienna/portal/services adapter/src/test/java/com/dominikdorn/javavienna/portal/

# Move main application class and configuration to bootstrap module
echo "Moving bootstrap files..."
git mv src/main/java/com/dominikdorn/javavienna/portal/Application.java bootstrap/src/main/java/com/dominikdorn/javavienna/portal/

# Move architecture tests to bootstrap module
echo "Moving architecture tests..."
git mv src/test/java/com/dominikdorn/javavienna/portal/architecture/HexagonalArchitectureTest.java bootstrap/src/test/java/com/dominikdorn/javavienna/portal/

# Move integration tests to bootstrap module
echo "Moving integration tests..."
git mv src/test/java/com/dominikdorn/javavienna/portal/integration bootstrap/src/test/java/com/dominikdorn/javavienna/portal/
git mv src/test/java/com/dominikdorn/javavienna/portal/config bootstrap/src/test/java/com/dominikdorn/javavienna/portal/

# Move resources
echo "Moving resources..."
git mv src/main/resources/application.properties bootstrap/src/main/resources/
git mv src/main/resources/application-local.properties bootstrap/src/main/resources/
git mv src/main/resources/application-dev.properties bootstrap/src/main/resources/
git mv src/main/resources/META-INF bootstrap/src/main/resources/
git mv src/main/resources/vaadin-featureflags.properties adapter/src/main/resources/

# Move test resources
git mv src/test/resources/keycloak.json bootstrap/src/test/resources/

# Move frontend resources to adapter module (UI layer)
echo "Moving frontend resources..."
git mv frontend adapter/
git mv package.json adapter/
git mv package-lock.json adapter/
git mv tsconfig.json adapter/
git mv types.d.ts adapter/
git mv vite.config.ts adapter/
git mv vite.generated.ts adapter/

echo "Refactoring complete! Please review the changes and update import statements as needed."