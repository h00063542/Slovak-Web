# 数据模型：SpionSvet.sk 产品爬取与采购清单系统

**功能分支**: `001-product-shopping`
**日期**: 2025-02-03

---

## 实体关系图 (ERD)

```
┌─────────────┐
│    User     │
│   (用户)    │
└──────┬──────┘
       │ 1
       │ has
       ▼
┌─────────────┐
│ShoppingList │
│ (购物清单)  │
└──────┬──────┘
       │ N
       │ contains
       ▼
┌─────────────────┐
│ShoppingListItem │
│  (清单项目)     │
└──────┬──────────┘
       │ N
       │ references
       ▼
┌─────────────┐
│  Product   │
│  (产品)    │
└──────┬──────┘
       │ referenced by
       ▼
┌─────────────┐
│SubmissionRecord│
│ (提交记录)   │
└─────────────┘
```

---

## 数据库表结构

### 1. users (用户表)

| 字段 | 类型 | 长度 | 约束 | 说明 |
|------|------|------|------|------|
| id | BIGINT | - | PK, AI | 主键 |
| username | VARCHAR | 50 | UNIQUE, NOT NULL | 用户名 |
| password | VARCHAR | 255 | NOT NULL | 密码（bcrypt 加密） |
| role | VARCHAR | 20 | NOT NULL | 角色（USER, ADMIN） |
| status | VARCHAR | 20 | NOT NULL | 状态（ACTIVE, LOCKED, DELETED） |
| failed_login_attempts | INT | - | DEFAULT 0 | 失败登录次数 |
| lock_until | DATETIME | - | NULL | 锁定到期时间 |
| last_login_time | DATETIME | - | NULL | 最后登录时间 |
| created_at | DATETIME | - | NOT NULL | 创建时间 |
| updated_at | DATETIME | - | NOT NULL | 更新时间 |

**索引**:
- `idx_username`: username (UNIQUE)
- `idx_status`: status
- `idx_role`: role

---

### 2. products (产品表)

| 字段 | 类型 | 长度 | 约束 | 说明 |
|------|------|------|------|------|
| id | BIGINT | - | PK, AI | 主键 |
| name_sk | VARCHAR | 500 | NOT NULL | 产品名称（斯洛伐克语） |
| name_cn | VARCHAR | 500 | - | 产品名称（中文翻译） |
| price | DECIMAL | (10,2) | NOT NULL | 价格（欧元） |
| category_path | JSON | - | - | 分类路径（斯语+中文） |
| attributes | JSON | - | - | 可选属性（颜色、尺寸等） |
| product_url | VARCHAR | 1000 | - | 产品 URL |
| image_url | VARCHAR | 1000 | - | 产品图片 URL |
| stock_status | VARCHAR | 50 | - | 库存状态 |
| last_updated | DATETIME | - | - | 最后更新时间（源网站） |
| created_at | DATETIME | - | NOT NULL | 创建时间 |
| updated_at | DATETIME | - | NOT NULL | 更新时间 |

**索引**:
- `idx_category`: category_path (用于分类筛选)
- `idx_name_sk`: name_sk (全文搜索)
- `idx_name_cn`: name_cn (全文搜索)

**示例 category_path**:
```json
[
  {"sk": "Špionážne kamery", "cn": "间谍摄像机"},
  {"sk": "Mini kamery", "cn": "迷你摄像机"}
]
```

**示例 attributes**:
```json
{
  "颜色": ["黑色", "白色"],
  "版本": ["标准版", "增强版"]
}
```

---

### 3. shopping_lists (购物清单表)

| 字段 | 类型 | 长度 | 约束 | 说明 |
|------|------|------|------|------|
| id | BIGINT | - | PK, AI | 主键 |
| name | VARCHAR | 200 | NOT NULL | 清单名称 |
| user_id | BIGINT | - | NOT NULL, FK → users(id) | 关联用户 |
| created_at | DATETIME | - | NOT NULL | 创建时间 |
| updated_at | DATETIME | - | NOT NULL | 最后修改时间 |

**索引**:
- `idx_user_id`: user_id
- `idx_updated_at`: updated_at (用于排序)

---

### 4. shopping_list_items (清单项目表)

| 字段 | 类型 | 长度 | 约束 | 说明 |
|------|------|------|------|------|
| id | BIGINT | - | PK, AI | 主键 |
| shopping_list_id | BIGINT | - | NOT NULL, FK → shopping_lists(id) | 关联清单 |
| product_id | BIGINT | - | NOT NULL, FK → products(id) | 关联产品 |
| selected_attributes | VARCHAR | 500 | - | 所选属性（如 "黑色/增强版"） |
| quantity | INT | - | NOT NULL, DEFAULT 1 | 数量 |
| notes | TEXT | - | - | 用户备注 |
| created_at | DATETIME | - | NOT NULL | 创建时间 |
| updated_at | DATETIME | - | NOT NULL | 更新时间 |

**索引**:
- `idx_shopping_list_id`: shopping_list_id
- `idx_product_id`: product_id
- `uk_list_product`: UNIQUE(shopping_list_id, product_id) - 防止重复添加同一产品

---

### 5. submission_records (提交记录表)

| 字段 | 类型 | 长度 | 约束 | 说明 |
|------|------|------|------|------|
| id | BIGINT | - | PK, AI | 主键 |
| reference_id | VARCHAR | 50 | UNIQUE, NOT NULL | 唯一参考 ID（如 PR-20250203-001） |
| name | VARCHAR | 200 | NOT NULL | 清单名称 |
| user_id | BIGINT | - | NOT NULL, FK → users(id) | 提交用户 |
| item_count | INT | - | NOT NULL | 产品数量 |
| json_data | JSON | - | - | 完清单数据（用于重新生成文档） |
| submitted_at | DATETIME | - | NOT NULL | 提交时间 |

**索引**:
- `idx_reference_id`: reference_id (UNIQUE)
- `idx_user_id`: user_id
- `idx_submitted_at`: submitted_at

**示例 json_data**:
```json
{
  "items": [
    {
      "productNameSk": "Mini Wi-Fi špionážna kamera Z6",
      "productNameCn": "迷你 Wi-Fi 间谍摄像机 Z6",
      "selectedAttributes": "黑色/增强版",
      "quantity": 2,
      "notes": "需要额外电源适配器",
      "productUrl": "https://www.spionsvet.sk/..."
    }
  ]
}
```

---

## 关系说明

### User ↔ ShoppingList
- **关系**: 一对多
- **说明**: 一个用户可以拥有多个购物清单

### ShoppingList ↔ ShoppingListItem
- **关系**: 一对多
- **说明**: 一个购物清单包含多个清单项目

### ShoppingListItem ↔ Product
- **关系**: 多对一
- **说明**: 多个清单项目可以关联同一个产品

### Product ↔ SubmissionRecord
- **关系**: 一对多
- **说明**: 一个产品可以出现在多个提交记录中（通过 JSON 存储）

### User ↔ SubmissionRecord
- **关系**: 一对多
- **说明**: 一个用户可以提交多个采购请求

---

## 级束与规则

### 数据完整性

1. **软删除**: 用户删除使用软删除（status = DELETED），保留历史数据
2. **级联删除**: 删除购物清单时级联删除清单项目
3. **唯一约束**: 同一清单不能添加相同产品（uk_list_product）

### 业务规则

1. **登录锁定**: 失败 5 次锁定 15 分钟
2. **会话超时**: 8 小时后需要重新登录
3. **清单所有权**: 用户只能访问自己创建的购物清单
4. **管理员权限**: 管理员可以查看所有提交记录

### 索引优化

1. **分类筛选**: category_path 索引
2. **全文搜索**: name_sk 和 name_cn 索引
3. **用户清单**: user_id 索引
4. **参考号查找**: reference_id 唯一索引

---

## 数据字典

### 用户角色

| 角色代码 | 角色名称 | 说明 |
|----------|----------|------|
| USER | 普通用户/采购员 | 可以浏览产品、创建和管理购物清单、提交采购请求 |
| ADMIN | 管理员 | 拥有所有权限，可以管理用户、查看所有提交记录 |

### 用户状态

| 状态代码 | 状态名称 | 说明 |
|----------|----------|------|
| ACTIVE | 活跃 | 正常状态，可以登录 |
| LOCKED | 已锁定 | 登录失败过多，临时锁定 |
| DELETED | 已删除 | 用户已删除，无法登录 |

### 产品库存状态

| 状态 | 说明 |
|------|------|
| in_stock | 有库存 |
| low_stock | 库存紧张 |
| out_of_stock | 缺货 |
| discontinued | 已停产 |

---

## 数据迁移脚本

### 初始化脚本 (sql/schema.sql)

```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS spionsvet
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE spionsvet;

-- 用户表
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 产品表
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 购物清单表
CREATE TABLE shopping_lists (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    user_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_updated_at (updated_at),
    FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 清单项目表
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 提交记录表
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 默认管理员用户（密码: admin123，需要实际使用时修改）
INSERT INTO users (username, password, role, status) VALUES
('admin', '$2a$10$N9mdY9x5xJ9V2x5x5x5x5x5x5x5x5x5x5', 'ADMIN', 'ACTIVE');
```

---

## 查询示例

### 常用查询

1. **获取用户的所有购物清单**
```sql
SELECT * FROM shopping_lists
WHERE user_id = ? AND status = 'ACTIVE'
ORDER BY updated_at DESC;
```

2. **获取购物清单及其项目**
```sql
SELECT s.*, i.id as item_id, i.selected_attributes, i.quantity, i.notes,
       p.name_sk, p.name_cn, p.price, p.product_url, p.image_url
FROM shopping_lists s
LEFT JOIN shopping_list_items i ON s.id = i.shopping_list_id
LEFT JOIN products p ON i.product_id = p.id
WHERE s.id = ?;
```

3. **搜索产品（斯洛伐克语或中文）**
```sql
SELECT * FROM products
WHERE name_sk LIKE ? OR name_cn LIKE ?
ORDER BY price ASC;
```

4. **按分类筛选产品**
```sql
SELECT * FROM products
WHERE category_path LIKE ?;
```

5. **管理员查看所有提交记录**
```sql
SELECT sr.*, u.username
FROM submission_records sr
JOIN users u ON sr.user_id = u.id
ORDER BY sr.submitted_at DESC;
```
