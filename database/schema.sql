-- ==========================================
-- SQL Script tạo Database cho To-Do List App
-- Database: MySQL Workbench
-- ==========================================

-- Tạo database (chạy lệnh này trong MySQL Workbench)
CREATE DATABASE IF NOT EXISTS todolist_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

-- Sử dụng database
USE todolist_db;

-- ==========================================
-- Bảng users
-- ==========================================
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==========================================
-- Bảng categories (Danh mục công việc)
-- ==========================================
CREATE TABLE IF NOT EXISTS categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    color VARCHAR(20) DEFAULT '#6366f1',
    icon VARCHAR(10) DEFAULT '📁',
    user_id BIGINT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    UNIQUE KEY unique_name_user (name, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==========================================
-- Bảng todos
-- ==========================================
CREATE TABLE IF NOT EXISTS todos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    completed BOOLEAN DEFAULT FALSE,
    priority ENUM('LOW', 'MEDIUM', 'HIGH') DEFAULT 'MEDIUM',
    due_date DATE,
    reminder_time DATETIME NULL,
    reminder_sent BOOLEAN DEFAULT FALSE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    user_id BIGINT NOT NULL,
    category_id BIGINT,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_user_completed (user_id, completed),
    INDEX idx_user_priority (user_id, priority),
    INDEX idx_user_due_date (user_id, due_date),
    INDEX idx_user_reminder (user_id, reminder_time, reminder_sent),
    INDEX idx_category_id (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==========================================
-- Nếu đã có bảng todos, thêm các cột mới
-- ==========================================
-- ALTER TABLE todos ADD COLUMN description VARCHAR(1000) AFTER title;
-- ALTER TABLE todos ADD COLUMN priority ENUM('LOW', 'MEDIUM', 'HIGH') DEFAULT 'MEDIUM' AFTER completed;
-- ALTER TABLE todos ADD COLUMN due_date DATE AFTER priority;
-- ALTER TABLE todos ADD COLUMN category_id BIGINT AFTER user_id;
-- ALTER TABLE todos ADD FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL;
-- ALTER TABLE todos ADD INDEX idx_user_priority (user_id, priority);
-- ALTER TABLE todos ADD INDEX idx_user_due_date (user_id, due_date);
-- ALTER TABLE todos ADD INDEX idx_category_id (category_id);

-- ==========================================
-- Thêm cột reminder (chạy nếu đã có bảng todos)
-- ==========================================
-- ALTER TABLE todos ADD COLUMN reminder_time DATETIME NULL AFTER due_date;
-- ALTER TABLE todos ADD COLUMN reminder_sent BOOLEAN DEFAULT FALSE AFTER reminder_time;
-- ALTER TABLE todos ADD INDEX idx_user_reminder (user_id, reminder_time, reminder_sent);


