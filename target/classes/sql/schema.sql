-- Table: users
CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL
);

-- Table: donors
CREATE TABLE IF NOT EXISTS donors (
    id INTEGER PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(100) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    blood_group VARCHAR(10) NOT NULL,
    last_donation_date DATE,
    latitude DOUBLE NOT NULL,
    longitude DOUBLE NOT NULL,
    contact_info VARCHAR(100) NOT NULL,
    FOREIGN KEY (username) REFERENCES users(username) ON DELETE CASCADE
);

-- Table: hospitals
CREATE TABLE IF NOT EXISTS hospitals (
    id INTEGER PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(100) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(255) NOT NULL,
    latitude DOUBLE NOT NULL,
    longitude DOUBLE NOT NULL,
    contact_info VARCHAR(100) NOT NULL,
    FOREIGN KEY (username) REFERENCES users(username) ON DELETE CASCADE
);

-- Table: blood_requests
CREATE TABLE IF NOT EXISTS blood_requests (
    id INTEGER PRIMARY KEY AUTO_INCREMENT,
    hospital_id INTEGER NOT NULL,
    blood_group VARCHAR(10) NOT NULL,
    bags_requested INTEGER NOT NULL,
    emergency_level VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    request_date DATE NOT NULL,
    FOREIGN KEY (hospital_id) REFERENCES hospitals(id) ON DELETE CASCADE
);

-- Table: notifications
CREATE TABLE IF NOT EXISTS notifications (
    id INTEGER PRIMARY KEY AUTO_INCREMENT,
    donor_id INTEGER NOT NULL,
    request_id INTEGER NOT NULL,
    message VARCHAR(255) NOT NULL,
    is_read TINYINT(1) DEFAULT 0,
    timestamp DATETIME NOT NULL,
    FOREIGN KEY (donor_id) REFERENCES donors(id) ON DELETE CASCADE,
    FOREIGN KEY (request_id) REFERENCES blood_requests(id) ON DELETE CASCADE
);

-- Seed user records if they do not exist
INSERT INTO users (username, password, role)
SELECT 'city_hospital', 'password', 'HOSPITAL'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'city_hospital');

INSERT INTO users (username, password, role)
SELECT 'john_doe', 'password', 'DONOR'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'john_doe');

INSERT INTO users (username, password, role)
SELECT 'jane_smith', 'password', 'DONOR'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'jane_smith');

INSERT INTO users (username, password, role)
SELECT 'bob_jones', 'password', 'DONOR'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'bob_jones');

-- Seed hospital records if they do not exist
INSERT INTO hospitals (username, name, address, latitude, longitude, contact_info)
SELECT 'city_hospital', 'City Central Hospital', '100 Broadway, New York, NY', 40.7128, -74.0060, '555-0199'
WHERE NOT EXISTS (SELECT 1 FROM hospitals WHERE username = 'city_hospital');

-- Seed donor records if they do not exist
INSERT INTO donors (username, name, blood_group, last_donation_date, latitude, longitude, contact_info)
SELECT 'john_doe', 'John Doe', 'O_PLUS', '2026-02-15', 40.7306, -73.9352, '555-0101'
WHERE NOT EXISTS (SELECT 1 FROM donors WHERE username = 'john_doe');

INSERT INTO donors (username, name, blood_group, last_donation_date, latitude, longitude, contact_info)
SELECT 'jane_smith', 'Jane Smith', 'O_MINUS', '2026-06-01', 40.6782, -73.9442, '555-0102'
WHERE NOT EXISTS (SELECT 1 FROM donors WHERE username = 'jane_smith');

INSERT INTO donors (username, name, blood_group, last_donation_date, latitude, longitude, contact_info)
SELECT 'bob_jones', 'Bob Jones', 'A_PLUS', '2026-01-10', 40.7589, -73.9851, '555-0103'
WHERE NOT EXISTS (SELECT 1 FROM donors WHERE username = 'bob_jones');
