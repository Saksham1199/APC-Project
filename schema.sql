-- Create databases for each service
CREATE DATABASE IF NOT EXISTS expense_db;
CREATE DATABASE IF NOT EXISTS user_group_db;
CREATE DATABASE IF NOT EXISTS user_db;

-- Switch to user_db
USE user_db;

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Switch to user_group_db
USE user_group_db;

-- Create user_group table
CREATE TABLE IF NOT EXISTS user_group (
    group_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Create user_group_members table for many-to-many relationship
CREATE TABLE IF NOT EXISTS user_group_members (
    group_id INT,
    user_id INT,
    joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (group_id, user_id),
    FOREIGN KEY (group_id) REFERENCES user_group(group_id) ON DELETE CASCADE
);

-- Switch to expense_db
USE expense_db;

-- Create expenses table
CREATE TABLE IF NOT EXISTS expenses (
    expense_id INT PRIMARY KEY AUTO_INCREMENT,
    group_id INT NOT NULL,
    paid_by INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    description VARCHAR(255) NOT NULL,
    expense_date TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Create expense_shares table for expense distribution
CREATE TABLE IF NOT EXISTS expense_shares (
    expense_id INT,
    user_id INT,
    share_amount DECIMAL(10,2) NOT NULL,
    status ENUM('PENDING', 'PAID') DEFAULT 'PENDING',
    PRIMARY KEY (expense_id, user_id),
    FOREIGN KEY (expense_id) REFERENCES expenses(expense_id) ON DELETE CASCADE
);

-- Insert sample test data for users
USE user_db;
INSERT INTO users (name, email, password) VALUES 
('John Doe', 'john@example.com', '$2a$10$dL4X/ZDAL.bNaF2DU5c7O.1mAQAAHYBBV5oZO9D.1mAQAAHYBBV5oZ'),
('Jane Smith', 'jane@example.com', '$2a$10$dL4X/ZDAL.bNaF2DU5c7O.1mAQAAHYBBV5oZO9D.1mAQAAHYBBV5oZ'),
('Bob Wilson', 'bob@example.com', '$2a$10$dL4X/ZDAL.bNaF2DU5c7O.1mAQAAHYBBV5oZO9D.1mAQAAHYBBV5oZ');

-- Insert sample test data for groups
USE group_db;
INSERT INTO groups (name) VALUES 
('Home Expenses'),
('Trip to Paris'),
('Office Lunch');

-- Insert sample group members
INSERT INTO group_members (group_id, user_id) VALUES 
(1, 1), (1, 2),  -- Home Expenses: John and Jane
(2, 1), (2, 2), (2, 3),  -- Trip to Paris: John, Jane, and Bob
(3, 2), (3, 3);  -- Office Lunch: Jane and Bob

-- Insert sample expenses
USE expense_db;
INSERT INTO expenses (group_id, paid_by, amount, description, expense_date) VALUES 
(1, 1, 100.00, 'Groceries', NOW()),
(1, 2, 50.00, 'Utilities', NOW()),
(2, 3, 300.00, 'Hotel Booking', NOW());

-- Insert sample expense shares
INSERT INTO expense_shares (expense_id, user_id, share_amount) VALUES 
(1, 1, 50.00), (1, 2, 50.00),  -- Split groceries between John and Jane
(2, 1, 25.00), (2, 2, 25.00),  -- Split utilities between John and Jane
(3, 1, 100.00), (3, 2, 100.00), (3, 3, 100.00);  -- Split hotel three ways