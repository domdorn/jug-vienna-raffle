#!/bin/bash

# Script to refactor Maven structure to consolidate application, adapter, and bootstrap modules into a single app module

set -e  # Exit on error

echo "Starting Maven module refactoring..."

# Create the app module directory structure
echo "Creating app module directory structure..."
mkdir -p app/src/main/java
mkdir -p app/src/main/resources
mkdir -p app/src/test/java
mkdir -p app/src/test/resources

# Move frontend resources from adapter to app
echo "Moving frontend resources..."
if [ -d "adapter/frontend" ]; then
    mv adapter/frontend app/src/main/
fi

# Move all source code from application module to app
echo "Moving application module sources..."
if [ -d "application/src/main/java" ]; then
    cp -r application/src/main/java/* app/src/main/java/ 2>/dev/null || true
fi
if [ -d "application/src/main/resources" ]; then
    cp -r application/src/main/resources/* app/src/main/resources/ 2>/dev/null || true
fi
if [ -d "application/src/test/java" ]; then
    cp -r application/src/test/java/* app/src/test/java/ 2>/dev/null || true
fi
if [ -d "application/src/test/resources" ]; then
    cp -r application/src/test/resources/* app/src/test/resources/ 2>/dev/null || true
fi

# Move all source code from adapter module to app
echo "Moving adapter module sources..."
if [ -d "adapter/src/main/java" ]; then
    cp -r adapter/src/main/java/* app/src/main/java/ 2>/dev/null || true
fi
if [ -d "adapter/src/main/resources" ]; then
    cp -r adapter/src/main/resources/* app/src/main/resources/ 2>/dev/null || true
fi
if [ -d "adapter/src/test/java" ]; then
    cp -r adapter/src/test/java/* app/src/test/java/ 2>/dev/null || true
fi
if [ -d "adapter/src/test/resources" ]; then
    cp -r adapter/src/test/resources/* app/src/test/resources/ 2>/dev/null || true
fi

# Move all source code from bootstrap module to app
echo "Moving bootstrap module sources..."
if [ -d "bootstrap/src/main/java" ]; then
    cp -r bootstrap/src/main/java/* app/src/main/java/ 2>/dev/null || true
fi
if [ -d "bootstrap/src/main/resources" ]; then
    cp -r bootstrap/src/main/resources/* app/src/main/resources/ 2>/dev/null || true
fi
if [ -d "bootstrap/src/test/java" ]; then
    cp -r bootstrap/src/test/java/* app/src/test/java/ 2>/dev/null || true
fi
if [ -d "bootstrap/src/test/resources" ]; then
    cp -r bootstrap/src/test/resources/* app/src/test/resources/ 2>/dev/null || true
fi

# Copy other configuration files from adapter
echo "Copying configuration files..."
for file in adapter/package.json adapter/package-lock.json adapter/tsconfig.json adapter/types.d.ts adapter/vite.config.ts adapter/vite.generated.ts; do
    if [ -f "$file" ]; then
        cp "$file" app/
    fi
done

# Copy other configuration files from bootstrap
for file in bootstrap/package.json bootstrap/package-lock.json bootstrap/tsconfig.json bootstrap/types.d.ts bootstrap/vite.config.ts bootstrap/vite.generated.ts; do
    if [ -f "$file" ]; then
        cp "$file" app/
    fi
done

echo "Module refactoring complete!"
echo ""
echo "Next steps:"
echo "1. Create app/pom.xml (see app-pom.xml for the content)"
echo "2. Update parent pom.xml to replace application, adapter, bootstrap modules with app"
echo "3. Run 'mvn clean install' to verify the build"
echo "4. Remove the old module directories: application, adapter, bootstrap"
echo ""
echo "Note: You may need to resolve any duplicate files or merge configurations manually."