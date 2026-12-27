-- ============================================================
-- LifeLink - Blood Donation Management System
-- MySQL 8.0 Database Schema
-- ============================================================

DROP DATABASE IF EXISTS lifelink;
CREATE DATABASE lifelink
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE lifelink;

-- ------------------------------------------------------------
-- 1. USERS (Shared authentication & profile table)
-- ------------------------------------------------------------
CREATE TABLE users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    phone         VARCHAR(15)  NOT NULL,
    city          VARCHAR(80)  NOT NULL,
    role          ENUM('ADMIN', 'DONOR', 'REQUESTER') NOT NULL DEFAULT 'REQUESTER',
    is_active     TINYINT(1)   NOT NULL DEFAULT 1,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_users_role (role),
    INDEX idx_users_city (city)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 2. DONORS (Extended medical/eligibility profile for DONOR users)
-- ------------------------------------------------------------
CREATE TABLE donors (
    donor_id            INT AUTO_INCREMENT PRIMARY KEY,
    user_id             INT NOT NULL UNIQUE,
    blood_group         ENUM('A+','A-','B+','B-','AB+','AB-','O+','O-') NOT NULL,
    age                 INT NOT NULL,
    gender              ENUM('MALE','FEMALE','OTHER') NOT NULL,
    weight_kg           DECIMAL(5,2) NOT NULL,
    last_donation_date  DATE NULL,
    availability_status ENUM('AVAILABLE','UNAVAILABLE') NOT NULL DEFAULT 'AVAILABLE',
    medical_notes       VARCHAR(500) NULL,
    address             VARCHAR(255) NULL,
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_donors_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_donor_age CHECK (age BETWEEN 18 AND 65),
    CONSTRAINT chk_donor_weight CHECK (weight_kg >= 45.00),

    INDEX idx_donors_group_status (blood_group, availability_status)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 3. BLOOD_REQUESTS (Submitted by requesters or donors needing blood)
-- ------------------------------------------------------------
CREATE TABLE blood_requests (
    request_id     INT AUTO_INCREMENT PRIMARY KEY,
    requester_id   INT NOT NULL,
    donor_id       INT NULL,
    patient_name   VARCHAR(100) NOT NULL,
    blood_group    ENUM('A+','A-','B+','B-','AB+','AB-','O+','O-') NOT NULL,
    units_required INT NOT NULL,
    hospital_name  VARCHAR(150) NOT NULL,
    city           VARCHAR(80)  NOT NULL,
    contact_phone  VARCHAR(15)  NOT NULL,
    urgency        ENUM('NORMAL','URGENT','CRITICAL') NOT NULL DEFAULT 'NORMAL',
    required_date  DATE NOT NULL,
    reason         VARCHAR(500) NULL,
    status         ENUM('PENDING','APPROVED','FULFILLED','REJECTED','CANCELLED') NOT NULL DEFAULT 'PENDING',
    admin_notes    VARCHAR(500) NULL,
    created_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_requests_requester
        FOREIGN KEY (requester_id) REFERENCES users(user_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_requests_donor
        FOREIGN KEY (donor_id) REFERENCES donors(donor_id)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT chk_units_required CHECK (units_required BETWEEN 1 AND 10),

    INDEX idx_requests_status (status),
    INDEX idx_requests_group_city (blood_group, city),
    INDEX idx_requests_urgency (urgency)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 4. DONATIONS (Completed blood donation history)
-- ------------------------------------------------------------
CREATE TABLE donations (
    donation_id   INT AUTO_INCREMENT PRIMARY KEY,
    donor_id      INT NOT NULL,
    request_id    INT NULL,
    blood_group   ENUM('A+','A-','B+','B-','AB+','AB-','O+','O-') NOT NULL,
    units_donated INT NOT NULL DEFAULT 1,
    donation_date DATE NOT NULL,
    hospital_name VARCHAR(150) NOT NULL,
    city          VARCHAR(80)  NOT NULL,
    remarks       VARCHAR(300) NULL,
    recorded_by   INT NULL,
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_donations_donor
        FOREIGN KEY (donor_id) REFERENCES donors(donor_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_donations_request
        FOREIGN KEY (request_id) REFERENCES blood_requests(request_id)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_donations_admin
        FOREIGN KEY (recorded_by) REFERENCES users(user_id)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT chk_units_donated CHECK (units_donated BETWEEN 1 AND 5),

    INDEX idx_donations_date (donation_date),
    INDEX idx_donations_donor (donor_id)
) ENGINE=InnoDB;
