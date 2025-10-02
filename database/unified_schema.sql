-- ============================================
-- Unified Expense Splitter Database Schema
-- Run this file to create everything in one go
-- =====================================
-- Drop the old separate databases (CAUTION: This deletes all data)
DROP DATABASE IF EXISTS expense_users;
DROP DATABASE IF EXISTS expense_groups;
DROP DATABASE IF EXISTS expense_bills;

-- Create the new unified database
CREATE DATABASE IF NOT EXISTS expense_splitter;
USE expense_splitter;

-- Drop existing tables if they exist (in correct order due to foreign keys)
DROP TABLE IF EXISTS expenses;
DROP TABLE IF EXISTS group_members;
DROP TABLE IF EXISTS `groups`;
DROP TABLE IF EXISTS users;

-- ============================================
-- Table 1: Users
-- ============================================
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_name (name)
);

-- ============================================
-- Table 2: Groups
-- ============================================
CREATE TABLE `groups` (
    group_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_name (name)
);

-- ============================================
-- Table 3: Group Members (Junction Table)
-- ============================================
CREATE TABLE group_members (
    group_id INT NOT NULL,
    user_id INT NOT NULL,
    joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (group_id, user_id),
    FOREIGN KEY (group_id) REFERENCES `groups`(group_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_group_id (group_id),
    INDEX idx_user_id (user_id)
);

-- ============================================
-- Table 4: Expenses
-- ============================================
CREATE TABLE expenses (
    expense_id INT AUTO_INCREMENT PRIMARY KEY,
    group_id INT NOT NULL,
    paid_by INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    description VARCHAR(255) NOT NULL,
    date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (group_id) REFERENCES `groups`(group_id) ON DELETE CASCADE,
    FOREIGN KEY (paid_by) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_group_id (group_id),
    INDEX idx_paid_by (paid_by),
    INDEX idx_date (date)
);

-- ============================================
-- Sample Data: Users
-- ============================================
INSERT INTO users (name, email, password) VALUES
('Alice Johnson', 'alice@example.com', 'password123'),
('Bob Smith', 'bob@example.com', 'password123'),
('Charlie Brown', 'charlie@example.com', 'password123'),
('Diana Prince', 'diana@example.com', 'password123'),
('Eve Wilson', 'eve@example.com', 'password123');

-- ============================================
-- Sample Data: Groups
-- ============================================
INSERT INTO `groups` (name) VALUES
('Goa Trip 2024'),
('Office Lunch'),
('Weekend Getaway'),
('Birthday Party'),
('Movie Night');

-- ============================================
-- Sample Data: Group Memberships
-- ============================================
INSERT INTO group_members (group_id, user_id) VALUES
-- Goa Trip 2024 (Group 1)
(1, 1), (1, 2), (1, 3),
-- Office Lunch (Group 2)
(2, 1), (2, 4), (2, 5),
-- Weekend Getaway (Group 3)
(3, 2), (3, 3), (3, 4),
-- Birthday Party (Group 4)
(4, 1), (4, 2), (4, 3), (4, 4), (4, 5),
-- Movie Night (Group 5)
(5, 3), (5, 4);

-- ============================================
-- Sample Data: Expenses
-- ============================================
INSERT INTO expenses (group_id, paid_by, amount, description, date) VALUES
-- Goa Trip expenses
(1, 1, 1200.00, 'Flight tickets for all', '2024-01-15 10:30:00'),
(1, 2, 800.00, 'Hotel booking', '2024-01-16 12:00:00'),
(1, 3, 300.00, 'Dinner at beachside restaurant', '2024-01-16 20:00:00'),
-- Office Lunch expenses
(2, 1, 150.00, 'Lunch at local cafe', '2024-02-10 13:00:00'),
(2, 4, 200.00, 'Snacks and drinks', '2024-02-10 15:00:00'),
-- Weekend Getaway expenses
(3, 2, 400.00, 'Cab fare for the weekend', '2024-03-05 09:00:00'),
(3, 3, 600.00, 'Accommodation for two nights', '2024-03-05 18:00:00'),
-- Birthday Party expenses
(4, 1, 250.00, 'Birthday cake and decorations', '2024-04-20 19:00:00'),
(4, 5, 300.00, 'Gifts for birthday person', '2024-04-20 20:00:00'),
-- Movie Night expenses
(5, 3, 100.00, 'Movie tickets for all', '2024-05-15 18:30:00');

-- ============================================
-- Verification
-- ============================================
SELECT '✓ Database created successfully!' AS Status;
SELECT 'expense_splitter' AS Database_Name;
SELECT COUNT(*) AS Total_Users FROM users;
SELECT COUNT(*) AS Total_Groups FROM `groups`;
SELECT COUNT(*) AS Total_Memberships FROM group_members;
SELECT COUNT(*) AS Total_Expenses FROM expenses;

-- Show all tables
SHOW TABLES;