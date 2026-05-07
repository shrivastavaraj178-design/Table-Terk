-- TableTrek Database Schema
-- Run this file in MySQL to set up your database

CREATE DATABASE IF NOT EXISTS tabletrek;
USE tabletrek;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    role ENUM('customer', 'admin') DEFAULT 'customer',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tables table (restaurant tables)
CREATE TABLE IF NOT EXISTS restaurant_tables (
    id INT AUTO_INCREMENT PRIMARY KEY,
    table_number INT UNIQUE NOT NULL,
    capacity INT NOT NULL,
    location VARCHAR(50) DEFAULT 'Main Hall',
    status ENUM('available', 'reserved', 'occupied') DEFAULT 'available'
);

-- Reservations table
CREATE TABLE IF NOT EXISTS reservations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    table_id INT NOT NULL,
    reservation_date DATE NOT NULL,
    reservation_time TIME NOT NULL,
    party_size INT NOT NULL,
    status ENUM('pending', 'confirmed', 'cancelled') DEFAULT 'confirmed',
    special_requests TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (table_id) REFERENCES restaurant_tables(id)
);

-- Waitlist table
CREATE TABLE IF NOT EXISTS waitlist (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    party_size INT NOT NULL,
    preferred_date DATE NOT NULL,
    preferred_time TIME NOT NULL,
    status ENUM('waiting', 'notified', 'removed') DEFAULT 'waiting',
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Insert default admin user (password: admin123)
INSERT IGNORE INTO users (name, email, password, role)
VALUES ('Admin', 'admin@tabletrek.com', 'admin123', 'admin');

-- Insert sample restaurant tables
INSERT IGNORE INTO restaurant_tables (table_number, capacity, location) VALUES
(1, 2, 'Window Side'),
(2, 2, 'Window Side'),
(3, 4, 'Main Hall'),
(4, 4, 'Main Hall'),
(5, 4, 'Main Hall'),
(6, 6, 'Main Hall'),
(7, 6, 'Private Room'),
(8, 8, 'Private Room'),
(9, 2, 'Outdoor Patio'),
(10, 4, 'Outdoor Patio');
