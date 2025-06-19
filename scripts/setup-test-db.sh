#!/bin/bash

# Script to set up the test database schema
echo "Setting up test database schema..."

# Run the PostgreSQL container if not already running
docker compose up -d postgres

# Wait for PostgreSQL to be ready
echo "Waiting for PostgreSQL to be ready..."
sleep 5

# Create the test schema
docker compose exec -T postgres psql -U juguser -d jugviennaraffle << EOF
-- Drop and recreate test schema to ensure clean state
DROP SCHEMA IF EXISTS test CASCADE;
CREATE SCHEMA test;

-- Grant all privileges on test schema to juguser
GRANT ALL PRIVILEGES ON SCHEMA test TO juguser;

-- Grant usage on public schema sequences to juguser (for Flyway)
GRANT USAGE ON SCHEMA public TO juguser;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO juguser;

-- Set default privileges for future objects
ALTER DEFAULT PRIVILEGES IN SCHEMA test GRANT ALL ON TABLES TO juguser;
ALTER DEFAULT PRIVILEGES IN SCHEMA test GRANT ALL ON SEQUENCES TO juguser;

-- Show created schemas
\dn
EOF

echo "Test database schema setup complete!"