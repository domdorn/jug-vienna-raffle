#!/bin/bash
set -e

# Script to be run ON THE PRODUCTION SERVER to set up the environment
# This prepares directories, logs into GHCR, and sets up docker-compose

DEPLOY_DIR="/opt/java-vienna"
DATA_DIR="/data/java-vienna"

echo "======================================"
echo "Java Vienna Portal - Production Setup"
echo "======================================"
echo ""

# Check if running as root or with sudo
if [ "$EUID" -ne 0 ]; then
   echo "⚠️  This script should be run with sudo"
   echo "   Run: sudo $0"
   exit 1
fi

# Check if Docker is installed
if ! command -v docker &> /dev/null; then
    echo "❌ Docker is not installed. Please install Docker first."
    exit 1
fi

# Check if docker-compose is available
if ! command -v docker-compose &> /dev/null && ! docker compose version &> /dev/null; then
    echo "❌ Docker Compose is not installed. Please install Docker Compose first."
    exit 1
fi

echo "📁 Creating directory structure..."
mkdir -p "${DEPLOY_DIR}"
mkdir -p "${DATA_DIR}/postgres"
mkdir -p "${DATA_DIR}/images"
mkdir -p "${DATA_DIR}/backups"

echo "✓ Directories created:"
echo "  - ${DEPLOY_DIR} (application files)"
echo "  - ${DATA_DIR}/postgres (database data)"
echo "  - ${DATA_DIR}/images (uploaded images)"
echo "  - ${DATA_DIR}/backups (backup files)"
echo ""

# Check if .env.production exists
if [ ! -f "${DEPLOY_DIR}/.env.production" ]; then
    echo "⚠️  .env.production file not found!"
    echo ""
    echo "Please create ${DEPLOY_DIR}/.env.production with your configuration."
    echo "You can use .env.production.example as a template."
    echo ""
    echo "Required variables:"
    echo "  - POSTGRES_PASSWORD"
    echo "  - JUG_VIENNA_CLIENT_SECRET"
    echo "  - GITHUB_TOKEN (for pulling images from GHCR)"
    echo "  - GITHUB_USERNAME"
    echo "  - GITHUB_ORG (optional, defaults to javavienna)"
    echo ""
    exit 1
fi

# Load environment variables
echo "📋 Loading configuration from ${DEPLOY_DIR}/.env.production..."
set -a
source "${DEPLOY_DIR}/.env.production"
set +a

# Validate required variables
REQUIRED_VARS=("POSTGRES_PASSWORD" "JUG_VIENNA_CLIENT_SECRET" "GITHUB_TOKEN" "GITHUB_USERNAME")
MISSING_VARS=()

for var in "${REQUIRED_VARS[@]}"; do
    if [ -z "${!var}" ]; then
        MISSING_VARS+=("$var")
    fi
done

if [ ${#MISSING_VARS[@]} -ne 0 ]; then
    echo "❌ Missing required environment variables in .env.production:"
    for var in "${MISSING_VARS[@]}"; do
        echo "  - $var"
    done
    exit 1
fi

echo "✓ Configuration loaded successfully"
echo ""

# Login to GitHub Container Registry
echo "🔐 Logging into GitHub Container Registry..."
echo "${GITHUB_TOKEN}" | docker login ghcr.io -u "${GITHUB_USERNAME}" --password-stdin

if [ $? -eq 0 ]; then
    echo "✓ Successfully logged into GHCR"
else
    echo "❌ Failed to login to GHCR"
    exit 1
fi
echo ""

# Check if docker-compose.production.yml exists
if [ ! -f "${DEPLOY_DIR}/docker-compose.production.yml" ]; then
    echo "❌ docker-compose.production.yml not found in ${DEPLOY_DIR}"
    echo "   Please upload it to the server first."
    exit 1
fi

# Set proper permissions
echo "🔒 Setting directory permissions..."
chown -R 999:999 "${DATA_DIR}/postgres"  # PostgreSQL container runs as UID 999
chmod 755 "${DATA_DIR}/images"
chmod 755 "${DATA_DIR}/backups"

echo "✓ Permissions set"
echo ""

echo "✅ Production environment setup complete!"
echo ""
echo "Next steps:"
echo "  1. Restore database (if migrating):"
echo "     cd ${DEPLOY_DIR} && ./scripts/restore-database.sh /path/to/database.sql"
echo ""
echo "  2. Restore images (if migrating):"
echo "     cd ${DEPLOY_DIR} && ./scripts/restore-images.sh /path/to/images.tar.gz"
echo ""
echo "  3. Start the application:"
echo "     cd ${DEPLOY_DIR}"
echo "     docker-compose -f docker-compose.production.yml --env-file .env.production up -d"
echo ""
echo "  4. Check status:"
echo "     docker-compose -f docker-compose.production.yml ps"
echo "     docker-compose -f docker-compose.production.yml logs -f"
echo ""
