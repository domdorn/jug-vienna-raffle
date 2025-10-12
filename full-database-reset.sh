#!/bin/bash
set -e

CONTAINER_NAME="java-vienna-portal-postgres"

if ! docker ps | grep -q $CONTAINER_NAME; then
  echo "PostgreSQL container is not running. Starting it..."
  docker-compose up -d postgres
  sleep 5
fi

echo "Performing a complete database reset..."

# Stop the PostgreSQL container
echo "Stopping PostgreSQL container..."
docker stop $CONTAINER_NAME

# Remove the persistent volume data
echo "Removing PostgreSQL data volume..."
rm -rf ./postgres-data

# Start the PostgreSQL container (it will create a fresh database)
echo "Starting PostgreSQL container with fresh data..."
docker-compose up -d postgres

# Wait for PostgreSQL to be ready
echo "Waiting for PostgreSQL to start..."
until docker exec $CONTAINER_NAME pg_isready -U juguser -d jugviennaraffle; do
  echo "PostgreSQL is unavailable - sleeping"
  sleep 1
done

echo "PostgreSQL is ready with a completely fresh database!"
echo "You can now start the application with: ./06_run-mvn-with-postgres.sh"