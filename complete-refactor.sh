#!/bin/bash

# Complete refactoring script to consolidate application, adapter, and bootstrap modules into app module

set -e  # Exit on error

echo "Starting complete Maven module refactoring..."

# Step 1: Run the basic refactoring script
echo "Step 1: Running basic refactoring..."
./refactor-to-app-module.sh

# Step 2: Create the app module pom.xml
echo "Step 2: Creating app/pom.xml..."
mkdir -p app
cp app-pom.xml app/pom.xml

# Step 3: Update the parent pom.xml
echo "Step 3: Backing up and updating parent pom.xml..."
cp pom.xml pom.xml.backup
cp parent-pom-updated.xml pom.xml

# Step 4: Clean up temporary files
echo "Step 4: Cleaning up temporary files..."
rm -f app-pom.xml parent-pom-updated.xml

echo ""
echo "================================================================"
echo "Refactoring complete! Next steps:"
echo "================================================================"
echo ""
echo "1. Review the changes:"
echo "   - Check app/ directory for merged code"
echo "   - Review app/pom.xml for correctness"
echo "   - Check parent pom.xml (backup saved as pom.xml.backup)"
echo ""
echo "2. Build the project to verify everything works:"
echo "   mvn clean install"
echo ""
echo "3. If build succeeds, remove old modules:"
echo "   rm -rf application/ adapter/ bootstrap/"
echo ""
echo "4. Update your IDE project configuration"
echo ""
echo "5. Commit the changes:"
echo "   git add ."
echo "   git commit -m 'Refactor: Consolidate modules into single app module'"
echo ""
echo "================================================================"