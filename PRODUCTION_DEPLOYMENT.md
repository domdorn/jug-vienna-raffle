# Production Deployment Guide

This guide covers the complete process for deploying Java Vienna Portal to a production server.

## Overview

The deployment process involves:
1. Creating a backup of your local development database and images
2. Uploading deployment files and backups to the production server
3. Setting up the production environment (directories, GHCR login, etc.)
4. Restoring data and starting the application

All persistent data is stored in `/data/java-vienna` on the production server.

## Prerequisites

### On Your Local Machine
- Local development environment with database populated
- SSH access to production server
- GitHub Personal Access Token with `repo` and `write:packages` permissions
- All deployment scripts (automatically created in `scripts/` directory)

### On Production Server
- Docker and Docker Compose installed
- Sudo access
- Ports 8080 (or custom port) available
- At least 10GB free space in `/data` partition

## Step 1: Prepare Production Server

### 1.1 Create Environment File

On your production server, create `/opt/java-vienna/.env.production`:

```bash
# Copy the example file
sudo mkdir -p /opt/java-vienna
sudo cp .env.production.example /opt/java-vienna/.env.production

# Edit with your actual credentials
sudo nano /opt/java-vienna/.env.production
```

**Required variables:**
```bash
# Application
PORT=8080
SERVER_PORT=8080

# Database (CHANGE THESE!)
POSTGRES_PASSWORD=your_secure_password_here
POSTGRES_USER=juguser
POSTGRES_DB=jugviennaraffle

# Keycloak (CHANGE THIS!)
JUG_VIENNA_CLIENT_SECRET=your_keycloak_client_secret

# GitHub Container Registry (for pulling images)
GITHUB_TOKEN=ghp_your_token_here
GITHUB_USERNAME=your_github_username
GITHUB_ORG=javavienna  # or your GitHub username

# Application URL
KEYCLOAK_APP_BASE_URL=https://java.wien/

# Docker Image
IMAGE_TAG=latest
```

### 1.2 Set File Permissions

```bash
sudo chmod 600 /opt/java-vienna/.env.production
```

## Step 2: Create Local Backup

On your local machine:

```bash
# Start your local PostgreSQL if not running
./start-postgres.sh

# Create backup
./scripts/backup-local.sh
```

This creates a timestamped backup in `./backups/YYYYMMDD-HHMMSS/` containing:
- `database.sql` - Full database dump
- `images.tar.gz` - All uploaded images (if any)
- `metadata.txt` - Backup information

**Note the timestamp** - you'll need it for deployment.

## Step 3: Deploy to Production

### Automated Deployment (Recommended)

Run the master deployment script from your local machine:

```bash
./scripts/deploy-to-production.sh <backup-timestamp> <server-address> [ssh-user]
```

**Example:**
```bash
./scripts/deploy-to-production.sh 20250112-143000 java.wien
# or with custom SSH user:
./scripts/deploy-to-production.sh 20250112-143000 java.wien deploy
```

This script will:
1. Upload all necessary files to the server
2. Upload database and images backup
3. Run production setup (create directories, login to GHCR)
4. Restore database and images
5. Pull latest Docker images from GHCR
6. Start the application

### Manual Deployment

If you prefer to deploy manually or the automated script fails:

#### 3.1 Upload Files to Server

```bash
TIMESTAMP="20250112-143000"  # Your backup timestamp
SERVER="java.wien"
SSH_USER="root"

# Create remote directories
ssh ${SSH_USER}@${SERVER} "sudo mkdir -p /opt/java-vienna/scripts /data/java-vienna/backups"

# Upload deployment files
scp docker-compose.production.yml ${SSH_USER}@${SERVER}:/opt/java-vienna/
scp scripts/*.sh ${SSH_USER}@${SERVER}:/opt/java-vienna/scripts/

# Upload backups
scp ./backups/${TIMESTAMP}/database.sql ${SSH_USER}@${SERVER}:/data/java-vienna/backups/
scp ./backups/${TIMESTAMP}/images.tar.gz ${SSH_USER}@${SERVER}:/data/java-vienna/backups/

# Make scripts executable
ssh ${SSH_USER}@${SERVER} "sudo chmod +x /opt/java-vienna/scripts/*.sh"
```

#### 3.2 Run Setup on Server

SSH into the server and run:

```bash
cd /opt/java-vienna
sudo ./scripts/setup-production.sh
```

This will:
- Create directory structure in `/data/java-vienna`
- Login to GitHub Container Registry
- Set proper permissions

#### 3.3 Restore Database

```bash
cd /opt/java-vienna
sudo ./scripts/restore-database.sh /data/java-vienna/backups/database.sql
```

#### 3.4 Restore Images (if you have any)

```bash
cd /opt/java-vienna
sudo ./scripts/restore-images.sh /data/java-vienna/backups/images.tar.gz
```

#### 3.5 Start Application

```bash
cd /opt/java-vienna
docker-compose -f docker-compose.production.yml --env-file .env.production up -d
```

## Step 4: Verify Deployment

### Check Container Status

```bash
cd /opt/java-vienna
docker-compose -f docker-compose.production.yml ps
```

Both containers should be "Up" and healthy.

### View Logs

```bash
# All logs
docker-compose -f docker-compose.production.yml logs -f

# Application logs only
docker-compose -f docker-compose.production.yml logs -f app

# Database logs only
docker-compose -f docker-compose.production.yml logs -f postgres
```

### Test Application

```bash
# Health check
curl http://localhost:8080/actuator/health

# Or open in browser
open http://your-server:8080
```

## Directory Structure on Production Server

```
/opt/java-vienna/                    # Application files
├── docker-compose.production.yml    # Production Docker Compose config
├── .env.production                  # Environment variables (not in git)
└── scripts/                         # Deployment scripts
    ├── setup-production.sh
    ├── restore-database.sh
    └── restore-images.sh

/data/java-vienna/                   # Persistent data
├── postgres/                        # PostgreSQL data (Docker volume)
├── images/                          # Uploaded images (Docker volume)
└── backups/                         # Backup files
    ├── database.sql
    └── images.tar.gz
```

## Common Operations

### Update Application

#### With New Code Changes

```bash
# On local machine:
# 1. Commit and push your changes
git add .
git commit -m "Your changes"
git push

# 2. GitHub Actions will automatically build and push to GHCR
# Wait for the build to complete at: https://github.com/javavienna/portal/actions

# 3. On production server, pull and restart:
cd /opt/java-vienna
docker-compose -f docker-compose.production.yml pull app
docker-compose -f docker-compose.production.yml up -d app
```

#### Without Code Changes (just restart)

```bash
cd /opt/java-vienna
docker-compose -f docker-compose.production.yml restart app
```

### View Application Logs

```bash
cd /opt/java-vienna
docker-compose -f docker-compose.production.yml logs -f app
```

### Backup Production Database

```bash
# Create backup
docker exec java-vienna-portal-postgres-prod pg_dump \
  -U juguser jugviennaraffle \
  > /data/java-vienna/backups/prod-backup-$(date +%Y%m%d-%H%M%S).sql

# Backup images
cd /data/java-vienna
tar -czf backups/images-$(date +%Y%m%d-%H%M%S).tar.gz images/
```

### Stop Application

```bash
cd /opt/java-vienna
docker-compose -f docker-compose.production.yml down
```

### Start Application

```bash
cd /opt/java-vienna
docker-compose -f docker-compose.production.yml up -d
```

### View Resource Usage

```bash
# Container resource usage
docker stats

# Disk usage
df -h /data/java-vienna
du -sh /data/java-vienna/*

# Database size
docker exec java-vienna-portal-postgres-prod psql -U juguser -d jugviennaraffle \
  -c "SELECT pg_size_pretty(pg_database_size('jugviennaraffle'));"
```

## Troubleshooting

### Application Won't Start

1. Check logs:
   ```bash
   docker-compose -f docker-compose.production.yml logs app
   ```

2. Verify environment variables:
   ```bash
   docker-compose -f docker-compose.production.yml config
   ```

3. Check if database is accessible:
   ```bash
   docker exec java-vienna-portal-postgres-prod pg_isready -U juguser
   ```

### Cannot Pull Docker Image

1. Verify GHCR login:
   ```bash
   docker login ghcr.io -u YOUR_USERNAME
   ```

2. Check if image exists:
   ```bash
   docker pull ghcr.io/javavienna/portal:latest
   ```

3. Verify your GitHub token has `repo` and `read:packages` permissions

### Database Connection Errors

1. Check PostgreSQL is running:
   ```bash
   docker-compose -f docker-compose.production.yml ps postgres
   ```

2. Check database credentials in `.env.production`

3. View PostgreSQL logs:
   ```bash
   docker-compose -f docker-compose.production.yml logs postgres
   ```

### Out of Disk Space

1. Check disk usage:
   ```bash
   df -h
   du -sh /data/java-vienna/*
   ```

2. Clean up old Docker images:
   ```bash
   docker system prune -a
   ```

3. Remove old backups:
   ```bash
   ls -lh /data/java-vienna/backups/
   # Remove old backup files as needed
   ```

## Security Considerations

1. **Environment Files**: Never commit `.env.production` to git
2. **File Permissions**: Keep `.env.production` with 600 permissions (readable only by owner)
3. **Secrets**: Use strong, unique passwords for database and Keycloak
4. **GitHub Token**: Use a token with minimum required permissions
5. **Firewall**: Only expose port 8080 through reverse proxy, not directly
6. **SSL/TLS**: Always use HTTPS in production (configure reverse proxy)
7. **Regular Backups**: Schedule regular database backups
8. **Updates**: Keep Docker images and base system up to date

## Production Checklist

Before going live:

- [ ] Strong database password set in `.env.production`
- [ ] Keycloak client secret configured
- [ ] GitHub token with correct permissions
- [ ] Reverse proxy configured with SSL/TLS
- [ ] Firewall rules configured
- [ ] Backup strategy in place
- [ ] Monitoring configured
- [ ] Log rotation configured
- [ ] Domain DNS configured correctly
- [ ] Application accessible and working

## Support

For issues or questions:
- Check application logs
- Review GitHub Actions build logs
- Check Docker container health
- Verify all environment variables are set correctly
