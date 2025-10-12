#!/bin/bash
set -e

echo "Starting PostgreSQL on port 15432..."

# Check if PostgreSQL container is already running
if docker ps | grep -q java-vienna-portal-postgres; then
  echo "PostgreSQL container is already running."
  echo "To restart with new port configuration, run: docker-compose down postgres && docker-compose up -d postgres"
else
  # Start PostgreSQL using docker-compose
  docker-compose up -d postgres
  
  # Wait for PostgreSQL to be ready
  echo "Waiting for PostgreSQL to start on port 15432..."
  until docker exec java-vienna-portal-postgres pg_isready -U juguser -d jugviennaraffle; do
    echo "PostgreSQL is unavailable - sleeping"
    sleep 1
  done
  
  echo "PostgreSQL is ready and listening on localhost:15432!"
fi

echo ""
echo "You can connect to PostgreSQL using:"
echo "  Host: localhost"
echo "  Port: 15432"
echo "  Database: jugviennaraffle"
echo "  Username: juguser"
echo "  Password: jugpassword"
echo ""
echo "JDBC URL: jdbc:postgresql://localhost:15432/jugviennaraffle"