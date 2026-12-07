-- ============================================================================
-- WRAMPATH MySQL Database Schema
-- AI-Powered Cold Email Outreach Platform for Indian Startups
-- ============================================================================

CREATE DATABASE IF NOT EXISTS wrampath
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE wrampath;

-- 1. users
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(190) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'USER',
    email_verified BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_users_email UNIQUE (email),
    INDEX idx_users_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. user_profiles
CREATE TABLE IF NOT EXISTS user_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(190) NOT NULL,
    college VARCHAR(220),
    degree VARCHAR(120),
    branch VARCHAR(120),
    graduation_year INT,
    programming_languages TEXT,
    frameworks TEXT,
    previous_companies TEXT,
    internships TEXT,
    work_experience TEXT,
    interests TEXT,
    preferred_job_roles TEXT,
    preferred_cities TEXT,
    preferred_industries TEXT,
    bio TEXT,
    resume_filename VARCHAR(255),
    resume_raw_text LONGTEXT,
    profile_completion_pct INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_user_profiles_user UNIQUE (user_id),
    CONSTRAINT fk_user_profiles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. user_education
CREATE TABLE IF NOT EXISTS user_education (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_profile_id BIGINT NOT NULL,
    institution VARCHAR(220) NOT NULL,
    degree VARCHAR(120),
    field_of_study VARCHAR(150),
    start_year INT,
    end_year INT,
    grade_or_cgpa VARCHAR(40),
    source_type VARCHAR(30) NOT NULL DEFAULT 'MANUAL',
    CONSTRAINT fk_user_education_profile FOREIGN KEY (user_profile_id) REFERENCES user_profiles(id) ON DELETE CASCADE,
    INDEX idx_user_education_profile (user_profile_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. user_skills
CREATE TABLE IF NOT EXISTS user_skills (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_profile_id BIGINT NOT NULL,
    skill_name VARCHAR(100) NOT NULL,
    category VARCHAR(40) NOT NULL DEFAULT 'GENERAL',
    proficiency VARCHAR(40),
    source_type VARCHAR(30) NOT NULL DEFAULT 'MANUAL',
    CONSTRAINT fk_user_skills_profile FOREIGN KEY (user_profile_id) REFERENCES user_profiles(id) ON DELETE CASCADE,
    CONSTRAINT uk_user_skill_name UNIQUE (user_profile_id, skill_name),
    INDEX idx_user_skills_name (skill_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. user_projects
CREATE TABLE IF NOT EXISTS user_projects (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_profile_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    technologies VARCHAR(500),
    project_url VARCHAR(300),
    duration VARCHAR(80),
    source_type VARCHAR(30) NOT NULL DEFAULT 'MANUAL',
    CONSTRAINT fk_user_projects_profile FOREIGN KEY (user_profile_id) REFERENCES user_profiles(id) ON DELETE CASCADE,
    INDEX idx_user_projects_profile (user_profile_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. startups
CREATE TABLE IF NOT EXISTS startups (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(180) NOT NULL,
    website VARCHAR(300) NOT NULL,
    industry VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    location VARCHAR(120) NOT NULL,
    founded_year INT,
    employee_size VARCHAR(60),
    funding_stage VARCHAR(80),
    careers_page VARCHAR(300),
    linkedin_url VARCHAR(300),
    company_contact_email VARCHAR(190),
    company_contact_type VARCHAR(60),
    company_contact_source VARCHAR(350),
    company_contact_verified_date DATE,
    source_url VARCHAR(350) NOT NULL,
    last_verified_date DATE NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_startups_name UNIQUE (name),
    INDEX idx_startups_industry (industry),
    INDEX idx_startups_location (location),
    INDEX idx_startups_funding_stage (funding_stage)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. founders
CREATE TABLE IF NOT EXISTS founders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    startup_id BIGINT NOT NULL,
    founder_name VARCHAR(180) NOT NULL,
    designation VARCHAR(150) NOT NULL,
    background TEXT,
    professional_experience TEXT,
    linkedin_url VARCHAR(300),
    public_email VARCHAR(190),
    email_source VARCHAR(250),
    verification_status VARCHAR(30) NOT NULL DEFAULT 'UNAVAILABLE',
    verification_date DATE,
    source_url VARCHAR(350) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_founders_startup FOREIGN KEY (startup_id) REFERENCES startups(id) ON DELETE CASCADE,
    CONSTRAINT uk_founder_startup_name UNIQUE (startup_id, founder_name),
    INDEX idx_founders_startup (startup_id),
    INDEX idx_founders_verification (verification_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. startup_technologies
CREATE TABLE IF NOT EXISTS startup_technologies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    startup_id BIGINT NOT NULL,
    technology_name VARCHAR(100) NOT NULL,
    CONSTRAINT fk_startup_tech_startup FOREIGN KEY (startup_id) REFERENCES startups(id) ON DELETE CASCADE,
    CONSTRAINT uk_startup_tech UNIQUE (startup_id, technology_name),
    INDEX idx_startup_tech_name (technology_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. founder_skills
CREATE TABLE IF NOT EXISTS founder_skills (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    founder_id BIGINT NOT NULL,
    skill_name VARCHAR(100) NOT NULL,
    CONSTRAINT fk_founder_skills_founder FOREIGN KEY (founder_id) REFERENCES founders(id) ON DELETE CASCADE,
    CONSTRAINT uk_founder_skill UNIQUE (founder_id, skill_name),
    INDEX idx_founder_skills_name (skill_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 10. startup_matches
CREATE TABLE IF NOT EXISTS startup_matches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    founder_id BIGINT NOT NULL,
    startup_id BIGINT NOT NULL,
    total_score DOUBLE NOT NULL,
    skills_score DOUBLE NOT NULL,
    industry_score DOUBLE NOT NULL,
    project_score DOUBLE NOT NULL,
    education_experience_score DOUBLE NOT NULL,
    role_score DOUBLE NOT NULL,
    location_score DOUBLE NOT NULL,
    shared_skills TEXT,
    relevant_projects TEXT,
    industry_connection VARCHAR(255),
    match_reason TEXT NOT NULL,
    calculated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_matches_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_matches_founder FOREIGN KEY (founder_id) REFERENCES founders(id) ON DELETE CASCADE,
    CONSTRAINT fk_matches_startup FOREIGN KEY (startup_id) REFERENCES startups(id) ON DELETE CASCADE,
    CONSTRAINT uk_user_founder_match UNIQUE (user_id, founder_id),
    INDEX idx_matches_user_score (user_id, total_score)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 11. email_drafts
CREATE TABLE IF NOT EXISTS email_drafts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    founder_id BIGINT NOT NULL,
    startup_id BIGINT NOT NULL,
    tone VARCHAR(40) NOT NULL DEFAULT 'PROFESSIONAL',
    subject VARCHAR(255) NOT NULL,
    body LONGTEXT NOT NULL,
    ai_model_used VARCHAR(100),
    generation_mode VARCHAR(30) NOT NULL DEFAULT 'OLLAMA',
    approved BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_email_drafts_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_email_drafts_founder FOREIGN KEY (founder_id) REFERENCES founders(id) ON DELETE CASCADE,
    CONSTRAINT fk_email_drafts_startup FOREIGN KEY (startup_id) REFERENCES startups(id) ON DELETE CASCADE,
    INDEX idx_email_drafts_user (user_id),
    INDEX idx_email_drafts_founder (founder_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 12. outreach_history
CREATE TABLE IF NOT EXISTS outreach_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    founder_id BIGINT NOT NULL,
    startup_id BIGINT NOT NULL,
    email_draft_id BIGINT NULL,
    recipient_email VARCHAR(190) NOT NULL,
    intended_founder_email VARCHAR(190),
    subject VARCHAR(255) NOT NULL,
    body_snapshot LONGTEXT,
    status VARCHAR(40) NOT NULL DEFAULT 'DRAFT',
    test_mode_only BOOLEAN NOT NULL DEFAULT TRUE,
    error_message TEXT,
    notes TEXT,
    follow_up_date DATE,
    sent_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_outreach_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_outreach_founder FOREIGN KEY (founder_id) REFERENCES founders(id) ON DELETE CASCADE,
    CONSTRAINT fk_outreach_startup FOREIGN KEY (startup_id) REFERENCES startups(id) ON DELETE CASCADE,
    CONSTRAINT fk_outreach_draft FOREIGN KEY (email_draft_id) REFERENCES email_drafts(id) ON DELETE SET NULL,
    INDEX idx_outreach_user_status (user_id, status),
    INDEX idx_outreach_follow_up (user_id, follow_up_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
