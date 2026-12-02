CREATE DATABASE IF NOT EXISTS ste_dimassi
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE ste_dimassi;

CREATE TABLE IF NOT EXISTS app_user (
  id BIGINT NOT NULL AUTO_INCREMENT,
  display_name VARCHAR(100) NOT NULL,
  email VARCHAR(254) NOT NULL,
  password_hash VARCHAR(60) NOT NULL,
  enabled BOOLEAN NOT NULL DEFAULT TRUE,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  CONSTRAINT uk_app_user_email UNIQUE (email)
);

INSERT INTO app_user (display_name, email, password_hash, enabled)
VALUES
  ('sami', 'sami@stedimassi.local', '$2a$12$23xHcuOjZyyfR38TDnM/rucqwcVGk1fgU5Lc6ADO/GMTLfdgDeI6W', TRUE),
  ('zied', 'zied@stedimassi.local', '$2a$12$vZaE8.Ic7tmCwuQtWmupp.panedEgMh8.7pQ7R7IHLcf.Il2pQhp2', TRUE)
ON DUPLICATE KEY UPDATE id = id;
