-- Initialize the multiplayer_clock database
-- This script runs when the PostgreSQL container starts for the first time

-- Create the database if it doesn't exist (though it should already exist from POSTGRES_DB)
-- CREATE DATABASE IF NOT EXISTS multiplayer_clock;

-- Grant all privileges to the postgres user
GRANT ALL PRIVILEGES ON DATABASE multiplayer_clock TO postgres;

-- Create any additional schemas or initial data if needed
-- (Hibernate will create the tables automatically based on our entities)
