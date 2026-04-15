-- Create the database
CREATE DATABASE IF NOT EXISTS lost_and_found_db;
USE lost_and_found_db;

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    username VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    mobile_number VARCHAR(20) NOT NULL,
    home_address TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create lost_items table
CREATE TABLE IF NOT EXISTS lost_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    item_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    description TEXT,
    location VARCHAR(150),
    date_lost DATE,
    contact_email VARCHAR(100) NOT NULL,
    mobile_number VARCHAR(20) NOT NULL,
    home_address TEXT NOT NULL,
    owner_username VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


-- Create found_items table
CREATE TABLE IF NOT EXISTS found_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    item_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    description TEXT,
    location VARCHAR(150),
    date_found DATE,
    contact_email VARCHAR(100) NOT NULL,
    mobile_number VARCHAR(20) NOT NULL,
    home_address TEXT NOT NULL,
    owner_username VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create cleared_items table for archiving
CREATE TABLE IF NOT EXISTS cleared_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    item_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    description TEXT,
    location VARCHAR(150),
    date_cleared TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    contact_email VARCHAR(100) NOT NULL,
    mobile_number VARCHAR(20) NOT NULL,
    home_address TEXT NOT NULL,
    original_type VARCHAR(10) NOT NULL -- 'lost' or 'found'
);

-- Create item_matches table to auto-detect matching items
CREATE TABLE IF NOT EXISTS item_matches (
    id INT AUTO_INCREMENT PRIMARY KEY,
    lost_item_id INT NOT NULL,
    found_item_id INT NOT NULL,
    match_score INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


-- Insert sample data for testing purposes
INSERT INTO users (name, username, password, mobile_number, home_address)
VALUES ('Student One', 'student1', 'password123', '123-456-7890', '123 College St');

INSERT INTO users (name, username, password, mobile_number, home_address)
VALUES ('Student Two', 'student2', 'password123', '098-765-4321', '456 Uni Ave');

INSERT INTO lost_items (item_name, category, description, location, date_lost, contact_email, mobile_number, home_address, owner_username) 
VALUES ('iPhone 13', 'phone', 'Blue iPhone 13 with clear case', 'Library 2nd Floor', '2023-10-15', 'student1@college.edu', '123-456-7890', '123 College St', 'student1');

INSERT INTO found_items (item_name, category, description, location, date_found, contact_email, mobile_number, home_address, owner_username) 
VALUES ('Black Wallet', 'wallet', 'Leather wallet containing a student ID', 'Cafeteria', '2023-10-16', 'student2@college.edu', '098-765-4321', '456 Uni Ave', 'student2');
