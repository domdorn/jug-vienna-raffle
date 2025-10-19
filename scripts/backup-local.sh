#!/bin/bash
set -e

# Script to create backups of database and images from local environment
# This creates dump files that can be restored on production

TIMESTAMP=$(date +%Y%m%d-%H%M%S)
BACKUP_DIR="./backups/${TIMESTAMP}"
CONTAINER_NAME="java-vienna-portal-postgres"
DB_NAME="jugviennaraffle"
DB_USER="juguser"
DB_PASSWORD="jugpassword"
IMAGES_DIR="./images"

echo "Creating backup at ${BACKUP_DIR}..."
mkdir -p "${BACKUP_DIR}"

# Check if PostgreSQL container is running
if ! docker ps | grep -q "${CONTAINER_NAME}"; then
    echo "❌ Error: PostgreSQL container '${CONTAINER_NAME}' is not running"
    echo "   Start it with: ./start-postgres.sh"
    exit 1
fi

# Backup database
echo "📦 Backing up database..."
docker exec "${CONTAINER_NAME}" pg_dump \
    -U "${DB_USER}" \
    -d "${DB_NAME}" \
    --clean \
    --if-exists \
    --no-owner \
    --no-acl \
    > "${BACKUP_DIR}/database.sql"

echo "✓ Database backed up to: ${BACKUP_DIR}/database.sql"

# Backup images if they exist
if [ -d "${IMAGES_DIR}" ] && [ "$(ls -A ${IMAGES_DIR})" ]; then
    echo "📦 Backing up images..."
    tar -czf "${BACKUP_DIR}/images.tar.gz" -C "${IMAGES_DIR}" .
    echo "✓ Images backed up to: ${BACKUP_DIR}/images.tar.gz"
else
    echo "⚠️  No images directory found or it's empty, skipping images backup"
fi

# Create a metadata file
cat > "${BACKUP_DIR}/metadata.txt" << EOF
Backup created: $(date)
Database: ${DB_NAME}
Database size: $(docker exec ${CONTAINER_NAME} psql -U ${DB_USER} -d ${DB_NAME} -c "SELECT pg_size_pretty(pg_database_size('${DB_NAME}'));" -t | xargs)
Images: $(if [ -f "${BACKUP_DIR}/images.tar.gz" ]; then ls -lh "${BACKUP_DIR}/images.tar.gz" | awk '{print $5}'; else echo "none"; fi)
EOF

echo ""
echo "✅ Backup complete!"
echo "   Location: ${BACKUP_DIR}"
echo "   Files:"
ls -lh "${BACKUP_DIR}"
echo ""
echo "To deploy this backup to production, run:"
echo "  ./scripts/deploy-to-production.sh ${TIMESTAMP} your-server.com"
