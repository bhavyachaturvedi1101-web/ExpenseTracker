-- ========================================
-- Expense Tracker API — Database Schema
-- ========================================
-- Run this script to create all tables and insert sample data.
-- Database: expense_tracker (MySQL 8.x)

CREATE DATABASE IF NOT EXISTS expense_tracker;
USE expense_tracker;

-- ----------------------------------------
-- Table: users
-- ----------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------
-- Table: categories
-- ----------------------------------------
CREATE TABLE IF NOT EXISTS categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    monthly_budget DECIMAL(10, 2) DEFAULT NULL,
    CONSTRAINT fk_categories_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT uq_user_category_name UNIQUE (user_id, name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------
-- Table: expenses
-- ----------------------------------------
CREATE TABLE IF NOT EXISTS expenses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL CHECK (amount > 0),
    description VARCHAR(255) NOT NULL,
    expense_date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_expenses_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_expenses_category FOREIGN KEY (category_id) REFERENCES categories(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ========================================
-- Sample Data
-- ========================================

-- Insert sample users
INSERT INTO users (name, email) VALUES ('Rahul Sharma', 'rahul.sharma@example.com');
INSERT INTO users (name, email) VALUES ('Priya Patel', 'priya.patel@example.com');

-- Insert sample categories for Rahul (user_id = 1)
INSERT INTO categories (user_id, name, monthly_budget) VALUES (1, 'Food', 5000.00);
INSERT INTO categories (user_id, name, monthly_budget) VALUES (1, 'Travel', 10000.00);
INSERT INTO categories (user_id, name, monthly_budget) VALUES (1, 'Bills', 3000.00);
INSERT INTO categories (user_id, name) VALUES (1, 'Entertainment');

-- Insert sample categories for Priya (user_id = 2)
INSERT INTO categories (user_id, name, monthly_budget) VALUES (2, 'Food', 4000.00);
INSERT INTO categories (user_id, name, monthly_budget) VALUES (2, 'Shopping', 8000.00);

-- Insert sample expenses for Rahul (at least 5 as required)
INSERT INTO expenses (user_id, category_id, amount, description, expense_date)
VALUES (1, 1, 250.00, 'Lunch at office canteen', '2025-05-01');

INSERT INTO expenses (user_id, category_id, amount, description, expense_date)
VALUES (1, 1, 800.00, 'Weekend dinner with family', '2025-05-03');

INSERT INTO expenses (user_id, category_id, amount, description, expense_date)
VALUES (1, 2, 3500.00, 'Train tickets to Mumbai', '2025-05-05');

INSERT INTO expenses (user_id, category_id, amount, description, expense_date)
VALUES (1, 3, 1200.00, 'Electricity bill payment', '2025-05-02');

INSERT INTO expenses (user_id, category_id, amount, description, expense_date)
VALUES (1, 3, 500.00, 'Internet bill payment', '2025-05-04');

INSERT INTO expenses (user_id, category_id, amount, description, expense_date)
VALUES (1, 4, 350.00, 'Movie tickets for Avengers', '2025-05-06');

-- Insert sample expenses for Priya
INSERT INTO expenses (user_id, category_id, amount, description, expense_date)
VALUES (2, 5, 600.00, 'Grocery shopping at mall', '2025-05-01');

INSERT INTO expenses (user_id, category_id, amount, description, expense_date)
VALUES (2, 6, 2500.00, 'New shoes purchase', '2025-05-07');
