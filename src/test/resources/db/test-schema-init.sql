-- Create test schema if it doesn't exist
CREATE SCHEMA IF NOT EXISTS test;

-- Grant all privileges on test schema to juguser
GRANT ALL PRIVILEGES ON SCHEMA test TO juguser;

-- Grant usage on public schema (for sequences)
GRANT USAGE ON SCHEMA public TO juguser;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO juguser;

-- Set default privileges for future objects
ALTER DEFAULT PRIVILEGES IN SCHEMA test GRANT ALL ON TABLES TO juguser;
ALTER DEFAULT PRIVILEGES IN SCHEMA test GRANT ALL ON SEQUENCES TO juguser;