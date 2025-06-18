#!/bin/bash
set -e

echo "Fixing Flyway migration issue with prize table..."

# Get the container ID
DB_CONTAINER=$(docker-compose ps -q postgres)

if [ -z "$DB_CONTAINER" ]; then
  echo "PostgreSQL container is not running. Starting it..."
  docker-compose up -d postgres
  sleep 5
  DB_CONTAINER=$(docker-compose ps -q postgres)
fi

# Fix the prize table issue by ensuring it exists before V3 tries to alter it
echo "Creating prize table if it doesn't exist..."
docker exec -i $DB_CONTAINER psql -U juguser -d jugviennaraffle -c "
CREATE TABLE IF NOT EXISTS prize (
    id BIGINT PRIMARY KEY,
    version INTEGER NOT NULL,
    name VARCHAR(255),
    winner VARCHAR(255),
    raffle_id BIGINT,
    CONSTRAINT fk_raffle FOREIGN KEY (raffle_id) REFERENCES raffle(id)
);"

# Update the flyway_schema_history table if needed
docker exec -i $DB_CONTAINER psql -U juguser -d jugviennaraffle -c "UPDATE flyway_schema_history SET checksum = -662664391 WHERE version = '5';"

echo "Flyway schema history and prize table fixed. You can now start the application."