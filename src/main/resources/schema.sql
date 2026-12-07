-- ==============================================================
-- BookVault / Library Management System - Database Schema (MySQL)
-- Database Name: project1
-- ==============================================================

CREATE DATABASE IF NOT EXISTS project1;
USE project1;

-- 1. Books Table
CREATE TABLE IF NOT EXISTS books (
    book_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    genre VARCHAR(100),
    total_pages INT DEFAULT 0,
    pages_read INT DEFAULT 0,
    status VARCHAR(50) DEFAULT 'Available',
    rating INT DEFAULT 5,
    favourite BOOLEAN DEFAULT FALSE,
    date_purchased DATE,
    borrowed BOOLEAN DEFAULT FALSE,
    borrowed_to VARCHAR(100),
    issue_date DATE,
    return_date DATE
);

-- 2. Students Table (Optional for standalone student management)
CREATE TABLE IF NOT EXISTS students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);

-- 3. Issue / Transaction Table (Optional for dedicated transaction logging)
CREATE TABLE IF NOT EXISTS issue_transactions (
    issue_id INT AUTO_INCREMENT PRIMARY KEY,
    book_id INT NOT NULL,
    student_id INT NOT NULL,
    issue_date DATE NOT NULL,
    return_date DATE,
    FOREIGN KEY (book_id) REFERENCES books(book_id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);

-- Sample Data (Optional)
INSERT INTO books (title, author, genre, total_pages, pages_read, status, rating, favourite, date_purchased, borrowed)
VALUES 
('Clean Code', 'Robert C. Martin', 'Computer Science', 464, 464, 'Available', 5, TRUE, '2024-01-15', FALSE),
('Effective Java', 'Joshua Bloch', 'Computer Science', 416, 200, 'Reading', 5, TRUE, '2024-02-10', FALSE),
('The Great Gatsby', 'F. Scott Fitzgerald', 'Literature', 180, 0, 'Available', 4, FALSE, '2024-03-01', FALSE);
