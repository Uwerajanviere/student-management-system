-- ============================================================
-- setup.sql — Student Management System
-- Run this script in PostgreSQL before starting the application.
--
-- Steps:
--   1. Open pgAdmin or psql
--   2. Run this entire script
--   3. Update DB_USER and DB_PASS in DatabaseConnection.java
-- ============================================================

-- 1. Create the database
--    (Run this line separately if your PostgreSQL client requires it,
--     e.g., in psql run: \c postgres  then execute the CREATE DATABASE line)
CREATE DATABASE student_management;

-- 2. Connect to the new database
--    In psql: \c student_management
--    In pgAdmin: open a query window on the student_management database.

-- 3. Create the students table
CREATE TABLE IF NOT EXISTS students (
    id          SERIAL          PRIMARY KEY,
    first_name  VARCHAR(100)    NOT NULL,
    last_name   VARCHAR(100)    NOT NULL,
    email       VARCHAR(150)    NOT NULL UNIQUE,
    department  VARCHAR(100)    NOT NULL,
    age         INTEGER         NOT NULL CHECK (age > 0 AND age <= 120)
);

-- 4. (Optional) Insert sample data to test the application
INSERT INTO students (first_name, last_name, email, department, age) VALUES
    ('Alice',   'Johnson',  'alice.johnson@uni.edu',   'Computer Science',    22),
    ('Bob',     'Williams', 'bob.williams@uni.edu',    'Electrical Engineering', 24),
    ('Carol',   'Martinez', 'carol.martinez@uni.edu',  'Mathematics',         21),
    ('David',   'Lee',      'david.lee@uni.edu',       'Business Administration', 23),
    ('Emma',    'Brown',    'emma.brown@uni.edu',      'Computer Science',    20),
    ('Frank',   'Davis',    'frank.davis@uni.edu',     'Physics',             25),
    ('Grace',   'Wilson',   'grace.wilson@uni.edu',    'Chemistry',           22),
    ('Henry',   'Taylor',   'henry.taylor@uni.edu',    'Mechanical Engineering', 26),
    ('Isabelle','Anderson', 'isabelle.anderson@uni.edu','Information Technology',21),
    ('Jack',    'Thomas',   'jack.thomas@uni.edu',     'Mathematics',         23);

-- Verify the data was inserted
SELECT * FROM students ORDER BY id;
