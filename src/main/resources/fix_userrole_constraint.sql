-- Fix the userrole check constraint to allow LOCAL_USER
-- Run this script in your PostgreSQL database

-- Drop the existing constraint
ALTER TABLE users DROP CONSTRAINT IF EXISTS users_userrole_check;

-- Add the new constraint with correct enum values
ALTER TABLE users ADD CONSTRAINT users_userrole_check 
    CHECK (userrole IN ('ADMIN', 'LOCAL_USER', 'OFFICIAL'));

