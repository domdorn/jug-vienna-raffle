# Deployment Guide for Java Vienna Portal

This guide explains how to deploy the Java Vienna Portal to production using GitHub Container Registry (GHCR).

## Prerequisites

- Docker installed on production server
- GitHub Personal Access Token (PAT) with `read:packages` permission
- PostgreSQL database configured
- Keycloak OAuth2 provider configured
- Required environment variables set

## Overview

The application is automatically built and published to GitHub Container Registry (GHCR) via GitHub Actions whenever code is pushed to the `main` or `jdbi` branches.

Image location: `ghcr.io/javavienna/portal:latest`

## Setup on Production Server

### 1. Log in to GHCR

On your production Linux server, log in to GHCR using your GitHub credentials:

```bash
echo $GITHUB_TOKEN | docker login ghcr.io -u YOUR_GITHUB_USERNAME --password-stdin
```

Replace:
- `GITHUB_TOKEN` with your GitHub Personal Access Token
- `YOUR_GITHUB_USERNAME` with your GitHub username

### 2. Create Required Directories

```bash
mkdir -p /opt/java-vienna-portal/images
mkdir -p /opt/java-vienna-portal/postgres-data
```

### 3. Configure Environment Variables

Create a file `/opt/java-vienna-portal/.env` with the following variables:

```bash
# Application settings
PORT=8080
SERVER_PORT=8080

# Database settings
POSTGRES_DB=jugviennaraffle
POSTGRES_USER=juguser
POSTGRES_PASSWORD=<secure-password>
POSTGRES_HOST=postgres
POSTGRES_PORT=5432

# Keycloak OAuth2 settings
JUG_VIENNA_CLIENT_SECRET=<your-keycloak-client-secret>

# Image storage
IMAGES_STORAGE_PATH=/app/images

# Optional: Logging level
LOGGING_LEVEL=INFO
```

### 4. Create docker-compose.yml for Production

Create `/opt/java-vienna-portal/docker-compose.yml`:

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:16
    container_name: java-vienna-portal-postgres
    environment:
      POSTGRES_DB: ${POSTGRES_DB}
      POSTGRES_USER: ${POSTGRES_USER}
      POSTGRES_PASSWORD: ${POSTGRES_PASSWORD}
    volumes:
      - ./postgres-data:/var/lib/postgresql/data
    networks:
      - portal-network
    restart: unless-stopped

  app:
    image: ghcr.io/javavienna/portal:latest
    container_name: java-vienna-portal-app
    depends_on:
      - postgres
    environment:
      SERVER_PORT: ${SERVER_PORT}
      SPRING_DATASOURCE_URL: jdbc:postgresql://${POSTGRES_HOST}:${POSTGRES_PORT}/${POSTGRES_DB}
      SPRING_DATASOURCE_USERNAME: ${POSTGRES_USER}
      SPRING_DATASOURCE_PASSWORD: ${POSTGRES_PASSWORD}
      JUG_VIENNA_CLIENT_SECRET: ${JUG_VIENNA_CLIENT_SECRET}
      LOGGING_LEVEL_ROOT: ${LOGGING_LEVEL}
    volumes:
      - ./images:/app/images
    ports:
      - "${PORT}:${SERVER_PORT}"
    networks:
      - portal-network
    restart: unless-stopped

networks:
  portal-network:
    driver: bridge
```

### 5. Start the Application

```bash
cd /opt/java-vienna-portal
docker-compose up -d
```

### 6. Verify Deployment

Check if containers are running:

```bash
docker-compose ps
```

Check application logs:

```bash
docker-compose logs -f app
```

Check PostgreSQL logs:

```bash
docker-compose logs -f postgres
```

## Updating to Latest Version

### Manual Update

```bash
cd /opt/java-vienna-portal
docker-compose pull
docker-compose up -d
```

This will pull the latest image from GHCR and restart the container.

### Automated Update Script

Create `/opt/java-vienna-portal/update.sh`:

```bash
#!/bin/bash
set -e

cd /opt/java-vienna-portal

echo "Pulling latest image from GHCR..."
docker-compose pull app

echo "Restarting application..."
docker-compose up -d app

echo "Cleaning up old images..."
docker image prune -f

echo "Deployment completed successfully!"
```

Make it executable:

```bash
chmod +x /opt/java-vienna-portal/update.sh
```

Run it to update:

```bash
./update.sh
```

## Rollback to Previous Version

If you need to rollback to a specific version:

```bash
# Find the previous image tag
docker images | grep ghcr.io/javavienna/portal

# Update docker-compose.yml to use specific tag, e.g.:
# image: ghcr.io/javavienna/portal:main-abc123

# Restart
docker-compose up -d
```

## Monitoring and Logs

### View real-time logs

```bash
docker-compose logs -f
```

### View specific service logs

```bash
docker-compose logs -f app
docker-compose logs -f postgres
```

### View logs with timestamps

```bash
docker-compose logs -t -f
```

## Backup and Restore

### Backup Database

```bash
docker exec java-vienna-portal-postgres pg_dump -U juguser jugviennaraffle > backup-$(date +%Y%m%d-%H%M%S).sql
```

### Restore Database

```bash
cat backup-YYYYMMDD-HHMMSS.sql | docker exec -i java-vienna-portal-postgres psql -U juguser -d jugviennaraffle
```

### Backup Images

```bash
tar -czf images-backup-$(date +%Y%m%d-%H%M%S).tar.gz /opt/java-vienna-portal/images
```

## Troubleshooting

### Application won't start

1. Check logs:
   ```bash
   docker-compose logs app
   ```

2. Verify environment variables:
   ```bash
   docker-compose config
   ```

3. Check if database is accessible:
   ```bash
   docker exec java-vienna-portal-postgres pg_isready -U juguser
   ```

### Database connection errors

1. Ensure PostgreSQL is running:
   ```bash
   docker-compose ps postgres
   ```

2. Check network connectivity:
   ```bash
   docker exec java-vienna-portal-app ping postgres
   ```

### Image pull fails

1. Verify GHCR login:
   ```bash
   docker login ghcr.io
   ```

2. Check if image exists:
   ```bash
   docker pull ghcr.io/javavienna/portal:latest
   ```

## Building and Pushing Manually

If you need to manually build and push images (instead of using GitHub Actions):

### Build locally

```bash
./02_build_docker_ghcr.sh
```

This builds the image with the tag `ghcr.io/javavienna/portal:latest`.

### Push to GHCR

First, log in to GHCR:

```bash
echo $GITHUB_TOKEN | docker login ghcr.io -u YOUR_GITHUB_USERNAME --password-stdin
```

Then push:

```bash
./02b_push_ghcr.sh
```

### Build with specific version

```bash
./02_build_docker_ghcr.sh v1.2.3
./02b_push_ghcr.sh v1.2.3
```

## GitHub Actions Workflow

The repository includes a GitHub Actions workflow (`.github/workflows/docker-publish.yml`) that automatically:

1. Builds the Docker image on every push to `main` or `jdbi` branches
2. Pushes the image to GHCR
3. Tags the image with:
   - `latest` (for main branch)
   - Branch name (e.g., `jdbi`)
   - Git commit SHA (e.g., `main-abc123`)
   - Semantic version tags (if you push git tags like `v1.0.0`)

The workflow uses the repository's `GITHUB_TOKEN` secret, which is automatically available and doesn't need to be configured.

## Security Notes

1. **Never commit secrets** to the repository
2. Store the `.env` file securely and restrict permissions:
   ```bash
   chmod 600 /opt/java-vienna-portal/.env
   ```
3. Use strong passwords for database and Keycloak
4. Regularly update base images and dependencies
5. Monitor security advisories for Docker images

## Performance Tuning

### Increase JVM memory

Add to the `app` service in docker-compose.yml:

```yaml
environment:
  JAVA_OPTS: "-Xmx2g -Xms1g"
```

### Database connection pool

Add to the `app` service:

```yaml
environment:
  SPRING_DATASOURCE_HIKARI_MAXIMUM_POOL_SIZE: 20
  SPRING_DATASOURCE_HIKARI_MINIMUM_IDLE: 5
```

## SSL/TLS Configuration

For production, use a reverse proxy like Nginx or Traefik to handle SSL/TLS termination.

Example Nginx configuration:

```nginx
server {
    listen 443 ssl http2;
    server_name java.wien;

    ssl_certificate /etc/letsencrypt/live/java.wien/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/java.wien/privkey.pem;

    location / {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```
