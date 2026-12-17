-- Smart Campus Complaint & Issue Management System
-- MySQL schema + seed data. Optional: the Spring Boot app also creates these tables
-- automatically (spring.jpa.hibernate.ddl-auto=update). Run this if you prefer manual setup.

CREATE DATABASE IF NOT EXISTS campus_complaints CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campus_complaints;

CREATE TABLE IF NOT EXISTS student (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    email         VARCHAR(120) NOT NULL UNIQUE,
    roll_number   VARCHAR(40)  UNIQUE,
    phone         VARCHAR(15),
    department    VARCHAR(80),
    password      VARCHAR(255) NOT NULL,          -- BCrypt hash
    role          VARCHAR(20)  NOT NULL DEFAULT 'STUDENT',   -- STUDENT | ADMIN
    created_at    DATETIME(6)  NOT NULL
);

CREATE TABLE IF NOT EXISTS category (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(80)  NOT NULL UNIQUE,
    description   VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS staff (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(100) NOT NULL,
    phone          VARCHAR(15),
    specialization VARCHAR(80)
);

CREATE TABLE IF NOT EXISTS complaint (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    complaint_id  VARCHAR(30) UNIQUE,              -- e.g. CMP-2026-00001
    title         VARCHAR(150)  NOT NULL,
    description   VARCHAR(2000) NOT NULL,
    location      VARCHAR(150)  NOT NULL,
    category_id   BIGINT NOT NULL,
    student_id    BIGINT NOT NULL,
    staff_id      BIGINT NULL,
    status        VARCHAR(20) NOT NULL DEFAULT 'PENDING',    -- PENDING | IN_PROGRESS | RESOLVED
    remarks       VARCHAR(1000),
    created_at    DATETIME(6) NOT NULL,
    updated_at    DATETIME(6),
    resolved_at   DATETIME(6),
    CONSTRAINT fk_complaint_category FOREIGN KEY (category_id) REFERENCES category(id),
    CONSTRAINT fk_complaint_student  FOREIGN KEY (student_id)  REFERENCES student(id),
    CONSTRAINT fk_complaint_staff    FOREIGN KEY (staff_id)    REFERENCES staff(id),
    INDEX idx_complaint_status (status),
    INDEX idx_complaint_student (student_id)
);

-- Seed data (the application's DataSeeder also inserts these on first start if tables are empty).
-- NOTE: the admin user is created by the application so that the password is BCrypt-hashed correctly.
INSERT IGNORE INTO category (name, description) VALUES
 ('Classroom Equipment', 'Damaged benches, projectors, boards, fans'),
 ('Wi-Fi / Network', 'Connectivity and internet issues'),
 ('Cleanliness / Washroom', 'Unclean washrooms, classrooms, corridors'),
 ('Electricity', 'Power cuts, faulty switches, lighting'),
 ('Water Supply', 'Drinking water and water shortage'),
 ('Other', 'Any other campus issue');

-- Handy reporting queries
-- SELECT status, COUNT(*) FROM complaint GROUP BY status;
-- SELECT c.name, COUNT(*) FROM complaint p JOIN category c ON c.id = p.category_id GROUP BY c.name;
