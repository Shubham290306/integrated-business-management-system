-- =====================================================================
-- Integrated Business Management System: initial database schema
-- Database: MySQL 8.x (InnoDB, utf8mb4)
-- Run this file first, then dummy_data.sql
-- =====================================================================

CREATE DATABASE IF NOT EXISTS integrated_business_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE integrated_business_db;

-- ---------------------------------------------------------------------
-- Shared: roles and users
-- ---------------------------------------------------------------------
CREATE TABLE roles (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  name        VARCHAR(30)  NOT NULL,
  description VARCHAR(100) NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_roles_name (name)
) ENGINE=InnoDB;

CREATE TABLE users (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  full_name     VARCHAR(100) NOT NULL,
  email         VARCHAR(120) NOT NULL,
  username      VARCHAR(50)  NOT NULL,
  password_hash VARCHAR(255) NOT NULL,   -- hashed (BCrypt), never plain text
  role_id       BIGINT UNSIGNED NOT NULL,
  is_active     TINYINT(1)   NOT NULL DEFAULT 1,
  created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_users_email (email),
  UNIQUE KEY uq_users_username (username),
  CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles (id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Module 1: Recruitment
-- ---------------------------------------------------------------------
CREATE TABLE jobs (
  id                  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  title               VARCHAR(150) NOT NULL,
  description         TEXT         NULL,
  qualification       VARCHAR(150) NULL,
  required_experience VARCHAR(50)  NULL,
  salary_min          DECIMAL(12,2) NULL,
  salary_max          DECIMAL(12,2) NULL,
  location            VARCHAR(100) NULL,
  status              ENUM('OPEN','CLOSED') NOT NULL DEFAULT 'OPEN',
  created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT chk_jobs_salary CHECK (salary_min IS NULL OR salary_max IS NULL OR salary_max >= salary_min)
) ENGINE=InnoDB;

CREATE TABLE candidates (
  id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  full_name        VARCHAR(100) NOT NULL,
  email            VARCHAR(120) NOT NULL,
  phone            VARCHAR(15)  NULL,
  qualification    VARCHAR(150) NULL,
  experience_years DECIMAL(4,1) NOT NULL DEFAULT 0,
  created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_candidates_email (email)
) ENGINE=InnoDB;

CREATE TABLE candidate_skills (
  id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  candidate_id BIGINT UNSIGNED NOT NULL,
  skill_name   VARCHAR(60) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_candidate_skill (candidate_id, skill_name),
  CONSTRAINT fk_skills_candidate FOREIGN KEY (candidate_id) REFERENCES candidates (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- A candidate applied to a job (link table between candidates and jobs)
CREATE TABLE job_applications (
  id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  job_id       BIGINT UNSIGNED NOT NULL,
  candidate_id BIGINT UNSIGNED NOT NULL,
  status       ENUM('APPLIED','SELECTED','REJECTED','ON_HOLD') NOT NULL DEFAULT 'APPLIED',
  applied_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_job_candidate (job_id, candidate_id),
  CONSTRAINT fk_apps_job       FOREIGN KEY (job_id)       REFERENCES jobs (id),
  CONSTRAINT fk_apps_candidate FOREIGN KEY (candidate_id) REFERENCES candidates (id)
) ENGINE=InnoDB;

CREATE TABLE interviews (
  id                  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  application_id      BIGINT UNSIGNED NOT NULL,
  interview_date      DATE         NOT NULL,
  interview_time      TIME         NOT NULL,
  interviewer_name    VARCHAR(100) NOT NULL,
  interviewer_contact VARCHAR(100) NULL,
  interview_status    ENUM('SCHEDULED','COMPLETED') NOT NULL DEFAULT 'SCHEDULED',
  interview_result    ENUM('PENDING','SELECTED','REJECTED','ON_HOLD') NOT NULL DEFAULT 'PENDING',
  remarks             VARCHAR(255) NULL,
  created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT fk_interviews_application FOREIGN KEY (application_id) REFERENCES job_applications (id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Module 2: Business / CRM
-- ---------------------------------------------------------------------
CREATE TABLE clients (
  id                    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  company_name          VARCHAR(150) NOT NULL,
  business_type         VARCHAR(100) NULL,
  address               VARCHAR(255) NULL,
  contact_person        VARCHAR(100) NOT NULL,
  contact_phone         VARCHAR(15)  NULL,
  contact_email         VARCHAR(120) NULL,
  business_requirements TEXT         NULL,
  status                ENUM('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  created_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE leads (
  id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  client_id        BIGINT UNSIGNED NULL,       -- filled when the lead is converted to a client
  lead_name        VARCHAR(150) NOT NULL,
  contact_person   VARCHAR(100) NULL,
  phone            VARCHAR(15)  NULL,
  email            VARCHAR(120) NULL,
  lead_source      VARCHAR(50)  NULL,
  product_service  VARCHAR(150) NULL,
  status           ENUM('NEW','IN_PROGRESS','CONVERTED','LOST') NOT NULL DEFAULT 'NEW',
  assigned_user_id BIGINT UNSIGNED NULL,
  remarks          VARCHAR(500) NULL,
  created_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT fk_leads_client FOREIGN KEY (client_id)        REFERENCES clients (id) ON DELETE SET NULL,
  CONSTRAINT fk_leads_user   FOREIGN KEY (assigned_user_id) REFERENCES users (id)   ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE followups (
  id                 BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  lead_id            BIGINT UNSIGNED NOT NULL,
  assigned_user_id   BIGINT UNSIGNED NULL,
  followup_date      DATE NOT NULL,
  next_followup_date DATE NULL,
  status             ENUM('SCHEDULED','COMPLETED') NOT NULL DEFAULT 'SCHEDULED',
  remarks            VARCHAR(500) NULL,
  created_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT fk_followups_lead FOREIGN KEY (lead_id)          REFERENCES leads (id) ON DELETE CASCADE,
  CONSTRAINT fk_followups_user FOREIGN KEY (assigned_user_id) REFERENCES users (id) ON DELETE SET NULL
) ENGINE=InnoDB;
-- Upcoming = SCHEDULED and followup_date >= today
-- Pending  = SCHEDULED and followup_date <  today
-- Completed = COMPLETED

-- ---------------------------------------------------------------------
-- Module 3: Financial Services (enquiry, application, status tracking only)
-- The system does NOT decide eligibility, KYC, credit or approval.
-- ---------------------------------------------------------------------
CREATE TABLE credit_card_applications (
  id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  customer_name   VARCHAR(100) NOT NULL,
  mobile          VARCHAR(15)  NOT NULL,
  email           VARCHAR(120) NULL,
  employment_type ENUM('SALARIED','SELF_EMPLOYED','BUSINESS','OTHER') NOT NULL,
  monthly_income  DECIMAL(12,2) NULL,
  city            VARCHAR(80)  NULL,
  required_card   VARCHAR(100) NULL,
  status          ENUM('NEW','DOCUMENTS_PENDING','SUBMITTED','UNDER_PROCESS','APPROVED','REJECTED','CLOSED')
                  NOT NULL DEFAULT 'NEW',
  created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE loan_applications (
  id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  customer_name   VARCHAR(100) NOT NULL,
  mobile          VARCHAR(15)  NOT NULL,
  email           VARCHAR(120) NULL,
  loan_type       ENUM('PERSONAL','BUSINESS','VEHICLE','OTHER') NOT NULL,
  employment_type ENUM('SALARIED','SELF_EMPLOYED','BUSINESS','OTHER') NOT NULL,
  monthly_income  DECIMAL(12,2) NULL,
  loan_amount     DECIMAL(14,2) NOT NULL,
  purpose         VARCHAR(255) NULL,
  city            VARCHAR(80)  NULL,
  status          ENUM('NEW_ENQUIRY','DOCUMENTS_PENDING','APPLICATION_SUBMITTED','UNDER_PROCESS','APPROVED','REJECTED','CLOSED')
                  NOT NULL DEFAULT 'NEW_ENQUIRY',
  created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Shared: documents (candidate resumes and financial application documents)
-- Exactly one of the three owner columns must be filled.
-- File contents are stored on the server; only the path is stored here.
-- verification_status only records that staff checked the file is present and readable.
-- It is NOT a KYC approval.
-- ---------------------------------------------------------------------
CREATE TABLE documents (
  id                         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  file_name                  VARCHAR(255) NOT NULL,
  file_type                  VARCHAR(20)  NULL,
  document_type              ENUM('RESUME','ID_PROOF','ADDRESS_PROOF','INCOME_PROOF','OTHER') NOT NULL DEFAULT 'OTHER',
  storage_path               VARCHAR(500) NOT NULL,
  candidate_id               BIGINT UNSIGNED NULL,
  credit_card_application_id BIGINT UNSIGNED NULL,
  loan_application_id        BIGINT UNSIGNED NULL,
  verification_status        ENUM('RECEIVED','VERIFIED') NOT NULL DEFAULT 'RECEIVED',
  uploaded_by                BIGINT UNSIGNED NULL,
  uploaded_at                TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT fk_docs_candidate FOREIGN KEY (candidate_id)               REFERENCES candidates (id),
  CONSTRAINT fk_docs_card      FOREIGN KEY (credit_card_application_id) REFERENCES credit_card_applications (id),
  CONSTRAINT fk_docs_loan      FOREIGN KEY (loan_application_id)        REFERENCES loan_applications (id),
  CONSTRAINT fk_docs_user      FOREIGN KEY (uploaded_by)                REFERENCES users (id) ON DELETE SET NULL,
  CONSTRAINT chk_docs_one_owner CHECK (
    (candidate_id IS NOT NULL) + (credit_card_application_id IS NOT NULL) + (loan_application_id IS NOT NULL) = 1
  )
) ENGINE=InnoDB;


-- ===== Screenshot 6.1: database and tables =====
USE integrated_business_db;
SHOW TABLES;

-- ===== Screenshot 6.2: table structure =====
DESCRIBE users;

-- ===== Screenshot 6.3:=====
SELECT * FROM jobs;
SELECT * FROM candidates;

-- ===== Screenshot 6.4: relationship evidence (foreign keys, 14 rows) =====
SELECT TABLE_NAME, COLUMN_NAME, REFERENCED_TABLE_NAME, REFERENCED_COLUMN_NAME
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'integrated_business_db'
  AND REFERENCED_TABLE_NAME IS NOT NULL
ORDER BY TABLE_NAME;

-- ===== Screenshot 6.5: constraint check (this one SHOULD show an error) =====
INSERT INTO documents (file_name, storage_path) VALUES ('test.pdf', 'uploads/test.pdf');

SELECT * FROM candidate_skills;

SELECT * FROM candidates;

SELECT * FROM clients;

SELECT * FROM credit_card_applications;

SELECT * FROM documents;

SELECT * FROM followups;

SELECT * FROM interviews;

USE integrated_business_db;

SELECT id, company_name, business_type, contact_person, contact_phone, contact_email, status
FROM clients;

SELECT 
    l.id,
    l.lead_name,
    l.lead_source,
    l.product_service,
    l.status AS lead_status,
    u.full_name AS assigned_executive,
    c.company_name AS converted_client
FROM leads l
LEFT JOIN users u ON l.assigned_user_id = u.id
LEFT JOIN clients c ON l.client_id = c.id;

SELECT 
    f.id,
    l.lead_name,
    f.followup_date,
    f.next_followup_date,
    f.status AS followup_status,
    f.remarks
FROM followups f
JOIN leads l ON f.lead_id = l.id
ORDER BY f.followup_date DESC;

SELECT 
    (SELECT COUNT(*) FROM clients) AS total_clients,
    (SELECT COUNT(*) FROM leads) AS total_leads,
    (SELECT COUNT(*) FROM leads WHERE status IN ('NEW', 'IN_PROGRESS')) AS active_leads,
    (SELECT COUNT(*) FROM leads WHERE status = 'CONVERTED') AS converted_leads,
    (SELECT COUNT(*) FROM followups WHERE status = 'SCHEDULED' AND followup_date < CURDATE()) AS pending_followups;