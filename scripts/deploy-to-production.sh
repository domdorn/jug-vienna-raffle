#!/bin/bash
set -e

# Master deployment script
# Run this FROM YOUR LOCAL MACHINE to deploy to production

if [ $# -lt 2 ]; then
    echo "Usage: $0 <backup-timestamp> <server-address> [ssh-user]"
    echo ""
    echo "Example:"
    echo "  $0 20250112-143000 java.wien"
    echo "  $0 20250112-143000 java.wien deploy"
    echo ""
    echo "This will upload and deploy the backup to the production server."
    exit 1
fi

BACKUP_TIMESTAMP="$1"
SERVER="$2"
SSH_USER="${3:-root}"
BACKUP_DIR="./backups/${BACKUP_TIMESTAMP}"
REMOTE_DEPLOY_DIR="/opt/java-vienna"
REMOTE_DATA_DIR="/data/java-vienna"

echo "================================================"
echo "Java Vienna Portal - Production Deployment"
echo "================================================"
echo ""
echo "Backup:  ${BACKUP_DIR}"
echo "Server:  ${SSH_USER}@${SERVER}"
echo "Deploy:  ${REMOTE_DEPLOY_DIR}"
echo "Data:    ${REMOTE_DATA_DIR}"
echo ""

# Check if backup directory exists
if [ ! -d "${BACKUP_DIR}" ]; then
    echo "❌ Backup directory not found: ${BACKUP_DIR}"
    echo ""
    echo "Create a backup first with: ./scripts/backup-local.sh"
    exit 1
fi

# Check if required files exist
if [ ! -f "${BACKUP_DIR}/database.sql" ]; then
    echo "❌ Database dump not found: ${BACKUP_DIR}/database.sql"
    exit 1
fi

# Check SSH connectivity
echo "🔐 Testing SSH connection to ${SERVER}..."
if ! ssh -q ${SSH_USER}@${SERVER} exit; then
    echo "❌ Cannot connect to ${SERVER}"
    echo "   Please check SSH configuration and server address"
    exit 1
fi
echo "✓ SSH connection successful"
echo ""

# Ask for confirmation
echo "This will:"
echo "  1. Upload deployment files to ${SERVER}"
echo "  2. Upload database and images backup"
echo "  3. Run production setup (create directories, login to GHCR)"
echo "  4. Restore database and images"
echo "  5. Pull latest Docker images"
echo "  6. Start the application"
echo ""
read -p "Continue with deployment? (yes/no): " -r
echo
if [[ ! $REPLY =~ ^[Yy][Ee][Ss]$ ]]; then
    echo "Deployment cancelled."
    exit 0
fi

echo "📤 Step 1: Uploading deployment files..."
# Create remote directories
ssh ${SSH_USER}@${SERVER} "mkdir -p ${REMOTE_DEPLOY_DIR}/scripts ${REMOTE_DATA_DIR}/backups"

# Upload docker-compose and scripts
scp docker-compose.production.yml ${SSH_USER}@${SERVER}:${REMOTE_DEPLOY_DIR}/
scp .env.production.example ${SSH_USER}@${SERVER}:${REMOTE_DEPLOY_DIR}/
scp scripts/setup-production.sh ${SSH_USER}@${SERVER}:${REMOTE_DEPLOY_DIR}/scripts/
scp scripts/restore-database.sh ${SSH_USER}@${SERVER}:${REMOTE_DEPLOY_DIR}/scripts/
scp scripts/restore-images.sh ${SSH_USER}@${SERVER}:${REMOTE_DEPLOY_DIR}/scripts/

# Make scripts executable
ssh ${SSH_USER}@${SERVER} "chmod +x ${REMOTE_DEPLOY_DIR}/scripts/*.sh"

echo "✓ Deployment files uploaded"
echo ""

echo "📤 Step 2: Uploading backup files..."
# Upload database dump
scp "${BACKUP_DIR}/database.sql" ${SSH_USER}@${SERVER}:${REMOTE_DATA_DIR}/backups/

# Upload images if they exist
if [ -f "${BACKUP_DIR}/images.tar.gz" ]; then
    scp "${BACKUP_DIR}/images.tar.gz" ${SSH_USER}@${SERVER}:${REMOTE_DATA_DIR}/backups/
    HAS_IMAGES=true
else
    HAS_IMAGES=false
    echo "⚠️  No images backup found, skipping images upload"
fi

echo "✓ Backup files uploaded"
echo ""

echo "🔧 Step 3: Running production setup..."
echo "---"
ssh -t ${SSH_USER}@${SERVER} "cd ${REMOTE_DEPLOY_DIR} && sudo ./scripts/setup-production.sh"
echo "---"
echo "✓ Production setup complete"
echo ""

echo "📥 Step 4: Restoring database..."
echo "---"
ssh -t ${SSH_USER}@${SERVER} "cd ${REMOTE_DEPLOY_DIR} && sudo ./scripts/restore-database.sh ${REMOTE_DATA_DIR}/backups/database.sql"
echo "---"
echo "✓ Database restored"
echo ""

if [ "$HAS_IMAGES" = true ]; then
    echo "📥 Step 5: Restoring images..."
    echo "---"
    ssh -t ${SSH_USER}@${SERVER} "cd ${REMOTE_DEPLOY_DIR} && sudo ./scripts/restore-images.sh ${REMOTE_DATA_DIR}/backups/images.tar.gz"
    echo "---"
    echo "✓ Images restored"
    echo ""
fi

echo "🐳 Step 6: Pulling latest Docker images..."
ssh ${SSH_USER}@${SERVER} "cd ${REMOTE_DEPLOY_DIR} && docker-compose -f docker-compose.production.yml --env-file .env.production pull"
echo "✓ Docker images pulled"
echo ""

echo "🚀 Step 7: Starting application..."
ssh ${SSH_USER}@${SERVER} "cd ${REMOTE_DEPLOY_DIR} && docker-compose -f docker-compose.production.yml --env-file .env.production up -d"
echo "✓ Application started"
echo ""

echo "⏳ Waiting for application to be healthy..."
sleep 10

echo ""
echo "📊 Checking deployment status..."
ssh ${SSH_USER}@${SERVER} "cd ${REMOTE_DEPLOY_DIR} && docker-compose -f docker-compose.production.yml ps"
echo ""

echo "✅ Deployment complete!"
echo ""
echo "Useful commands:"
echo "  View logs:    ssh ${SSH_USER}@${SERVER} 'cd ${REMOTE_DEPLOY_DIR} && docker-compose -f docker-compose.production.yml logs -f'"
echo "  Check status: ssh ${SSH_USER}@${SERVER} 'cd ${REMOTE_DEPLOY_DIR} && docker-compose -f docker-compose.production.yml ps'"
echo "  Restart app:  ssh ${SSH_USER}@${SERVER} 'cd ${REMOTE_DEPLOY_DIR} && docker-compose -f docker-compose.production.yml restart app'"
echo "  Stop all:     ssh ${SSH_USER}@${SERVER} 'cd ${REMOTE_DEPLOY_DIR} && docker-compose -f docker-compose.production.yml down'"
echo ""
echo "Application should be available at: http://${SERVER}:8080"
echo "(Or https://java.wien if you've configured a reverse proxy)"
echo ""
