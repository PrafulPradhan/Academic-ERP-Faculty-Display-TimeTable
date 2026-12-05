-- ============================================================================
-- ESD Mini Project - Problem Statement 3.4: Faculty Display TimeTable
-- File: create_faculty_timetable.sql
-- Purpose: DDL script to create the database and all normalized tables with
--          primary keys, column data types, NOT NULL, and CHECK constraints.
--          Foreign keys and composite unique constraints are applied separately
--          in alter_faculty_timetable.sql per class best practices.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS academic_erp
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE academic_erp;

-- Clean drop order (child tables first) for idempotent re-runs
DROP TABLE IF EXISTS student_courses;
DROP TABLE IF EXISTS specialisation_course;
DROP TABLE IF EXISTS course_schedule;
DROP TABLE IF EXISTS faculty_courses;
DROP TABLE IF EXISTS user_accounts;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS specialisation;
DROP TABLE IF EXISTS domains;
DROP TABLE IF EXISTS employees;
DROP TABLE IF EXISTS departments;

-- 1. Departments
CREATE TABLE departments (
    department_id INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL UNIQUE,
    capacity      INT          NOT NULL,
    CONSTRAINT chk_departments_capacity CHECK (capacity > 0)
) ENGINE=InnoDB;

-- 2. Employees (Faculty and Academic Staff)
CREATE TABLE employees (
    employee_id     INT AUTO_INCREMENT PRIMARY KEY,
    first_name      VARCHAR(60)  NOT NULL,
    last_name       VARCHAR(60)  NOT NULL,
    email           VARCHAR(150) NOT NULL UNIQUE,
    title           VARCHAR(100) NOT NULL,
    photograph_path VARCHAR(255) NULL,
    department      INT          NOT NULL
) ENGINE=InnoDB;

-- 3. User Accounts (Google OAuth + RBAC mapping)
CREATE TABLE user_accounts (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    email         VARCHAR(150) NOT NULL UNIQUE,
    full_name     VARCHAR(120) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    is_active     BOOLEAN      NOT NULL DEFAULT TRUE,
    employee_id   INT          NULL UNIQUE,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login_at TIMESTAMP    NULL,
    CONSTRAINT chk_user_accounts_role CHECK (role IN ('ADMIN', 'FACULTY'))
) ENGINE=InnoDB;

-- 4. Domains (Academic Programs and Batches)
CREATE TABLE domains (
    domain_id     INT AUTO_INCREMENT PRIMARY KEY,
    program       VARCHAR(80)  NOT NULL,
    batch         VARCHAR(40)  NOT NULL,
    capacity      INT          NOT NULL,
    qualification VARCHAR(100) NOT NULL,
    CONSTRAINT chk_domains_capacity CHECK (capacity > 0)
) ENGINE=InnoDB;

-- 5. Specialisation
CREATE TABLE specialisation (
    specialisation_id INT AUTO_INCREMENT PRIMARY KEY,
    code              VARCHAR(30)  NOT NULL UNIQUE,
    name              VARCHAR(120) NOT NULL,
    description       VARCHAR(500) NULL,
    year              INT          NOT NULL,
    credits_required  INT          NOT NULL,
    CONSTRAINT chk_specialisation_year    CHECK (year >= 2000 AND year <= 2100),
    CONSTRAINT chk_specialisation_credits CHECK (credits_required > 0)
) ENGINE=InnoDB;

-- 6. Courses
CREATE TABLE courses (
    course_id   INT AUTO_INCREMENT PRIMARY KEY,
    course_code VARCHAR(30)  NOT NULL UNIQUE,
    name        VARCHAR(150) NOT NULL,
    description VARCHAR(500) NULL,
    year        INT          NOT NULL,
    term        VARCHAR(30)  NOT NULL,
    faculty     VARCHAR(120) NULL,
    credits     INT          NOT NULL,
    capacity    INT          NOT NULL,
    CONSTRAINT chk_courses_year     CHECK (year >= 2000 AND year <= 2100),
    CONSTRAINT chk_courses_credits  CHECK (credits > 0 AND credits <= 12),
    CONSTRAINT chk_courses_capacity CHECK (capacity > 0)
) ENGINE=InnoDB;

-- 7. Faculty_Courses (Join table: Employees <-> Courses)
CREATE TABLE faculty_courses (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    faculty   INT NOT NULL,
    course_id INT NOT NULL
) ENGINE=InnoDB;

-- 8. Course_Schedule (Timetable Slots & Rooms per Course)
CREATE TABLE course_schedule (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    course_id INT         NOT NULL,
    time      VARCHAR(40) NOT NULL,
    day       VARCHAR(20) NOT NULL,
    room      VARCHAR(30) NOT NULL,
    building  VARCHAR(80) NOT NULL,
    CONSTRAINT chk_course_schedule_day CHECK (
        day IN ('MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY')
    )
) ENGINE=InnoDB;

-- 9. Specialisation_Course (Join table: Specialisation <-> Courses)
CREATE TABLE specialisation_course (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    specialisation_id INT NOT NULL,
    course_id         INT NOT NULL
) ENGINE=InnoDB;

-- 10. Students
CREATE TABLE students (
    student_id      INT AUTO_INCREMENT PRIMARY KEY,
    roll_number     VARCHAR(30)  NOT NULL UNIQUE,
    first_name      VARCHAR(60)  NOT NULL,
    last_name       VARCHAR(60)  NOT NULL,
    email           VARCHAR(150) NOT NULL UNIQUE,
    photograph_path VARCHAR(255) NULL,
    cgpa            DECIMAL(4,2) NOT NULL,
    total_credits   INT          NOT NULL DEFAULT 0,
    graduation_year INT          NOT NULL,
    domain          INT          NOT NULL,
    specialisation  INT          NULL,
    CONSTRAINT chk_students_cgpa    CHECK (cgpa >= 0.00 AND cgpa <= 10.00),
    CONSTRAINT chk_students_credits CHECK (total_credits >= 0),
    CONSTRAINT chk_students_grad    CHECK (graduation_year >= 2000 AND graduation_year <= 2100)
) ENGINE=InnoDB;

-- 11. Student_Courses (Join table: Students <-> Courses enrollment)
CREATE TABLE student_courses (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT          NOT NULL,
    course_id  INT          NOT NULL,
    comments   VARCHAR(255) NULL
) ENGINE=InnoDB;
