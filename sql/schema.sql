-- OpsPilot database (MySQL 8). Running this file again resets all data.
DROP DATABASE IF EXISTS opspilot;
CREATE DATABASE opspilot;
USE opspilot;

CREATE TABLE teams (
  team_id INT PRIMARY KEY AUTO_INCREMENT,
  team_name VARCHAR(60) NOT NULL UNIQUE,
  description VARCHAR(200)
);

CREATE TABLE users (
  user_id INT PRIMARY KEY AUTO_INCREMENT,
  full_name VARCHAR(80) NOT NULL,
  email VARCHAR(100) NOT NULL UNIQUE,
  password_hash VARCHAR(64) NOT NULL,
  role ENUM('EMPLOYEE','IT_AGENT','ADMIN') NOT NULL,
  department VARCHAR(60),
  team_id INT NULL,
  FOREIGN KEY (team_id) REFERENCES teams(team_id)
);

CREATE TABLE incidents (
  incident_id INT PRIMARY KEY AUTO_INCREMENT,
  ticket_no VARCHAR(20) NOT NULL UNIQUE,
  title VARCHAR(120) NOT NULL,
  description VARCHAR(1000) NOT NULL,
  category ENUM('NETWORK','HARDWARE','SOFTWARE','SECURITY','ACCOUNT','OTHER') NOT NULL,
  location VARCHAR(80) NOT NULL,
  people_affected INT NOT NULL DEFAULT 1,
  priority ENUM('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL,
  priority_score INT NOT NULL,
  status ENUM('OPEN','ASSIGNED','IN_PROGRESS','RESOLVED','CLOSED') NOT NULL DEFAULT 'OPEN',
  reported_by INT NOT NULL,
  assigned_to INT NULL,
  team_id INT NULL,
  duplicate_of INT NULL,
  created_at DATETIME NOT NULL,
  sla_deadline DATETIME NOT NULL,
  resolved_at DATETIME NULL,
  sla_breached BOOLEAN NOT NULL DEFAULT FALSE,
  root_cause VARCHAR(100) NULL,
  FOREIGN KEY (reported_by) REFERENCES users(user_id),
  FOREIGN KEY (assigned_to) REFERENCES users(user_id),
  FOREIGN KEY (team_id) REFERENCES teams(team_id),
  FOREIGN KEY (duplicate_of) REFERENCES incidents(incident_id)
);

CREATE TABLE incident_updates (
  update_id INT PRIMARY KEY AUTO_INCREMENT,
  incident_id INT NOT NULL,
  updated_by INT NOT NULL,
  old_status VARCHAR(20),
  new_status VARCHAR(20) NOT NULL,
  note VARCHAR(500),
  updated_at DATETIME NOT NULL,
  FOREIGN KEY (incident_id) REFERENCES incidents(incident_id),
  FOREIGN KEY (updated_by) REFERENCES users(user_id)
);

INSERT INTO teams (team_name, description) VALUES
 ('Network Support', 'Wi-Fi, LAN, internet and routers'),
 ('Hardware Support', 'Computers, printers and peripherals'),
 ('Software Support', 'Applications, OS and licenses'),
 ('Security Team', 'Accounts, passwords and security');
