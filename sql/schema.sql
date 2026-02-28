-- 数据库初始化脚本：SpionSvet.sk 产品爬取与采购清单系统
-- 版本: 1.0.0
-- 日期: 2025-02-03

-- 创建数据库
CREATE DATABASE IF NOT EXISTS spionsvet
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE spionsvet;

-- =============================================================================
-- 用户表
-- =============================================================================
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    failed_login_attempts INT NOT NULL DEFAULT 0,
    lock_until DATETIME DEFAULT NULL,
    last_login_time DATETIME DEFAULT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_status (status),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 产品表
-- =============================================================================
CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name_sk VARCHAR(500) NOT NULL,
    name_cn VARCHAR(500),
    price DECIMAL(10,2) NOT NULL,
    category_path JSON,
    attributes JSON,
    product_url VARCHAR(1000),
    image_url VARCHAR(1000),
    stock_status VARCHAR(50),
    last_updated DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category ((CAST(category_path AS CHAR(255)))),
    FULLTEXT INDEX ft_name_sk (name_sk),
    FULLTEXT INDEX ft_name_cn (name_cn)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 购物清单表
-- =============================================================================
CREATE TABLE shopping_lists (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    user_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_updated_at (updated_at),
    FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 清单项目表
-- =============================================================================
CREATE TABLE shopping_list_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    shopping_list_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    selected_attributes VARCHAR(500),
    quantity INT NOT NULL DEFAULT 1,
    notes TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_shopping_list_id (shopping_list_id),
    INDEX idx_product_id (product_id),
    UNIQUE KEY uk_list_product (shopping_list_id, product_id),
    FOREIGN KEY (shopping_list_id) REFERENCES shopping_lists(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 提交记录表
-- =============================================================================
CREATE TABLE submission_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    reference_id VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    user_id BIGINT NOT NULL,
    item_count INT NOT NULL,
    json_data JSON NOT NULL,
    submitted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_reference_id (reference_id),
    INDEX idx_user_id (user_id),
    INDEX idx_submitted_at (submitted_at),
    FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 默认数据
-- =============================================================================

-- 默认管理员用户（密码: admin123，请在生产环境中修改）
-- 密码使用 bcrypt 加密，cost=10
INSERT INTO users (username, password, role, status) VALUES
('admin', '$2a$10$N9qV8U5M5pF5x5x5x5x5xO', 'ADMIN', 'ACTIVE');
