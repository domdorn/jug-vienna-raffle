#!/bin/bash
set -e

# Script to restore database from SQL dump
# Run this ON THE PRODUCTION SERVER

if [ $# -lt 1 ]; then
    echo "Usage: $0 <database-dump.sql>"
    echo ""
    echo "Example:"
    echo "  $0 /data/java-vienna/backups/database.sql"
    exit 1
fi

DUMP_FILE="$1"
CONTAINER_NAME="java-vienna-portal-postgres-prod"
DB_NAME="${POSTGRES_DB:-jugviennaraffle}"
DB_USER="${POSTGRES_USER:-juguser}"

# Check if dump file exists
if [ ! -f "${DUMP_FILE}" ]; then
    echo "❌ Dump file not found: ${DUMP_FILE}"
    exit 1
fi

echo "======================================"
echo "Database Restore"
echo "======================================"
echo "Dump file: ${DUMP_FILE}"
echo "Container: ${CONTAINER_NAME}"
echo "Database:  ${DB_NAME}"
echo ""

# Check if PostgreSQL container is running
if ! docker ps | grep -q "${CONTAINER_NAME}"; then
    echo "❌ PostgreSQL container '${CONTAINER_NAME}' is not running"
    echo "   Start it with:"
    echo "   docker-compose -f docker-compose.production.yml up -d postgres"
    exit 1
fi

# Wait for PostgreSQL to be ready
echo "⏳ Waiting for PostgreSQL to be ready..."
until docker exec "${CONTAINER_NAME}" pg_isready -U "${DB_USER}" -d "${DB_NAME}"; do
    echo "   PostgreSQL is unavailable - sleeping"
    sleep 1
done
echo "✓ PostgreSQL is ready"
echo ""

# Ask for confirmation
echo "⚠️  WARNING: This will replace all data in the database!"
echo ""
read -p "Are you sure you want to continue? (yes/no): " -r
echo
if [[ ! $REPLY =~ ^[Yy][Ee][Ss]$ ]]; then
    echo "Restore cancelled."
    exit 0
fi

# Restore the database
echo "📥 Restoring database..."
cat "${DUMP_FILE}" | docker exec -i "${CONTAINER_NAME}" psql -U "${DB_USER}" -d "${DB_NAME}"

if [ $? -eq 0 ]; then
    echo ""
    echo "✅ Database restored successfully!"
else
    echo ""
    echo "❌ Database restore failed!"
    exit 1
fi

# Show database statistics
echo ""
echo "Database statistics:"
docker exec "${CONTAINER_NAME}" psql -U "${DB_USER}" -d "${DB_NAME}" -c "SELECT schemaname,tablename,n_live_tup FROM pg_stat_user_tables ORDER BY n_live_tup DESC;"
