-- Database schema for the portfolio project
-- MySQL 8+
-- Run in MySQL Workbench, or: mysql -u root -p < portfolio_db.sql
-- This SQL includes tables for the current project and planned multi-user profiles.
-- The Java entities/repositories must also be implemented before the app can use the planned tables.

CREATE DATABASE IF NOT EXISTS portfolio_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE portfolio_db;
-- Existing installations made from the earlier draft users table need these additions once:
-- ALTER TABLE users
--   ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
--   ADD COLUMN updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
--   ADD COLUMN last_login_at DATETIME NULL;

-- Existing installations made from the earlier draft projects table also need these once:
-- ALTER TABLE projects
--   ADD COLUMN owner_user_id BIGINT NULL,
--   ADD KEY idx_projects_owner_user_id (owner_user_id),
--   ADD CONSTRAINT fk_projects_owner FOREIGN KEY (owner_user_id)
--     REFERENCES users (id) ON DELETE SET NULL;
-- Accounts: store a password hash, never a plain-text password.
CREATE TABLE IF NOT EXISTS users (
  id BIGINT NOT NULL AUTO_INCREMENT,
  full_name VARCHAR(150) NOT NULL,
  email VARCHAR(254) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  last_login_at DATETIME NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_users_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS user_profiles (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  display_name VARCHAR(100) NOT NULL,
  bio TEXT NULL,
  country VARCHAR(80) NULL,
  timezone VARCHAR(80) NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_profiles_user_id (user_id),
  CONSTRAINT fk_user_profiles_user FOREIGN KEY (user_id)
    REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
-- Portfolio projects. owner_user_id is nullable for compatibility with existing Project code;
-- new multi-user features should set it and the Java Project entity should map it.
CREATE TABLE IF NOT EXISTS projects (
  id BIGINT NOT NULL AUTO_INCREMENT,
  owner_user_id BIGINT NULL,
  title VARCHAR(255) NOT NULL,
  description TEXT NOT NULL,
  github_url VARCHAR(255) NULL,
  demo_url VARCHAR(255) NULL,
  image_url VARCHAR(255) NULL,
  PRIMARY KEY (id),
  KEY idx_projects_owner_user_id (owner_user_id),
  CONSTRAINT fk_projects_owner FOREIGN KEY (owner_user_id)
    REFERENCES users (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS categories (
  id BIGINT NOT NULL AUTO_INCREMENT,
  parent_id BIGINT NULL,
  name VARCHAR(120) NOT NULL,
  slug VARCHAR(140) NOT NULL,
  description TEXT NULL,
  is_active BOOLEAN NOT NULL DEFAULT TRUE,
  PRIMARY KEY (id),
  UNIQUE KEY uk_categories_slug (slug),
  CONSTRAINT fk_categories_parent FOREIGN KEY (parent_id)
    REFERENCES categories (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS services (
  id BIGINT NOT NULL AUTO_INCREMENT,
  seller_user_id BIGINT NOT NULL,
  category_id BIGINT NOT NULL,
  title VARCHAR(180) NOT NULL,
  slug VARCHAR(220) NOT NULL,
  description TEXT NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  delivery_days INT NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_services_slug (slug),
  KEY idx_services_status_category (status, category_id),
  KEY idx_services_seller (seller_user_id),
  CONSTRAINT fk_services_seller FOREIGN KEY (seller_user_id)
    REFERENCES users (id) ON DELETE CASCADE,
  CONSTRAINT fk_services_category FOREIGN KEY (category_id)
    REFERENCES categories (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS service_packages (
  id BIGINT NOT NULL AUTO_INCREMENT,
  service_id BIGINT NOT NULL,
  name VARCHAR(80) NOT NULL,
  description TEXT NULL,
  price DECIMAL(12,2) NOT NULL,
  delivery_days INT NOT NULL,
  revision_limit INT NOT NULL DEFAULT 0,
  is_active BOOLEAN NOT NULL DEFAULT TRUE,
  PRIMARY KEY (id),
  KEY idx_service_packages_service (service_id),
  CONSTRAINT fk_service_packages_service FOREIGN KEY (service_id)
    REFERENCES services (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO categories (name, slug, description, is_active) VALUES
  ('Lập trình & Công nghệ', 'lap-trinh-cong-nghe', 'Website, phần mềm và tự động hóa', TRUE),
  ('Thiết kế', 'thiet-ke', 'Thiết kế giao diện, đồ họa và thương hiệu', TRUE),
  ('Viết & Dịch thuật', 'viet-dich-thuat', 'Nội dung, biên tập và dịch thuật', TRUE),
  ('Marketing số', 'marketing-so', 'SEO, quảng cáo và mạng xã hội', TRUE);
CREATE TABLE IF NOT EXISTS skills (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  name VARCHAR(100) NOT NULL,
  proficiency VARCHAR(50) NULL,
  PRIMARY KEY (id),
  KEY idx_skills_user_id (user_id),
  CONSTRAINT fk_skills_user FOREIGN KEY (user_id)
    REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS certificates (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  name VARCHAR(200) NOT NULL,
  issuer VARCHAR(200) NULL,
  issued_at DATE NULL,
  credential_url VARCHAR(500) NULL,
  PRIMARY KEY (id),
  KEY idx_certificates_user_id (user_id),
  CONSTRAINT fk_certificates_user FOREIGN KEY (user_id)
    REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS awards (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  name VARCHAR(200) NOT NULL,
  issuer VARCHAR(200) NULL,
  awarded_at DATE NULL,
  description TEXT NULL,
  PRIMARY KEY (id),
  KEY idx_awards_user_id (user_id),
  CONSTRAINT fk_awards_user FOREIGN KEY (user_id)
    REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- If this becomes a Fiverr-style marketplace, plan separate tables for services/gigs,
-- orders, messages, reviews, and uploaded-file metadata. Add them after those workflows
-- and their Java entities are defined; do not store uploaded file contents in these tables.
