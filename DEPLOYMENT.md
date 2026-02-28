# SpionSvet 产品采购系统 - 部署与启动文档

## 项目概述

SpionSvet 产品采购系统是一个用于从斯洛伐克电商网站 SpionSvet.sk 爬取产品信息、创建购物清单并生成采购请求的 Web 应用。

### 主要功能

- 🔐 用户认证与授权（管理员/普通用户）
- 📦 产品目录浏览（双语显示：斯洛伐克语/中文）
- 🛒 购物清单管理（支持属性选择、数量、备注）
- 📄 采购请求提交与导出（Excel/CSV）
- 👥 后台管理（提交记录、用户管理）

### 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Java 17, Spring Boot 3.2, Spring Security, Spring Data JPA |
| 前端 | React 18, TypeScript, Vite, Ant Design, React Query |
| 数据库 | MySQL 8.0 |
| 容器化 | Docker, Docker Compose, Nginx |

---

## 前置要求

### 开发环境

- **Java**: JDK 17+
- **Node.js**: 20+
- **Maven**: 3.9+
- **MySQL**: 8.0+
- **Git**

### 生产环境（Docker）

- **Docker**: 20.10+
- **Docker Compose**: 2.20+

---

## 快速开始（Docker 一键启动）

### 1. 克隆项目

```bash
git clone <repository-url>
cd Slovak-Web
```

### 2. 配置环境变量

创建 `.env` 文件（可选，有默认配置）：

```bash
# 数据库密码
DB_PASSWORD=your_secure_password

# 后端端口
BACKEND_PORT=8080

# 前端端口
FRONTEND_PORT=3000
```

### 3. 启动所有服务

```bash
docker-compose up -d
```

### 4. 初始化数据库

首次启动会自动执行 `sql/schema.sql` 初始化数据库。

### 5. 访问应用

- **前端**: http://localhost:3000
- **后端 API**: http://localhost:8080/api

### 默认账户

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | `admin` | `admin123` |

---

## 开发模式启动

### 后端启动

#### 1. 配置数据库

```bash
# 创建数据库
mysql -u root -p
CREATE DATABASE spionsvet CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'spionsvet'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON spionsvet.* TO 'spionsvet'@'localhost';
FLUSH PRIVILEGES;
```

#### 2. 配置后端

编辑 `backend/src/main/resources/application-dev.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/spionsvet
    username: spionsvet
    password: your_password
```

#### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端将在 http://localhost:8080 启动。

### 前端启动

#### 1. 安装依赖

```bash
cd frontend
npm install
```

#### 2. 配置前端

创建 `frontend/.env.development`：

```bash
VITE_API_BASE_URL=http://localhost:8080/api
```

#### 3. 启动前端

```bash
npm run dev
```

前端将在 http://localhost:3000 启动。

---

## 生产部署

### 方式一：Docker Compose（推荐）

#### 1. 构建镜像

```bash
docker-compose build
```

#### 2. 启动服务

```bash
docker-compose up -d
```

#### 3. 查看日志

```bash
# 所有服务
docker-compose logs -f

# 特定服务
docker-compose logs -f backend
docker-compose logs -f frontend
docker-compose logs -f mysql
```

#### 4. 停止服务

```bash
docker-compose down
```

### 方式二：单独部署

#### 后端部署

```bash
# 构建
cd backend
mvn clean package -DskipTests

# 运行
java -jar target/backend-*.jar
```

#### 前端部署

```bash
# 构建
cd frontend
npm run build

# 使用 Nginx 部署
docker build -t spionsvet-frontend .
docker run -p 80:80 spionsvet-frontend
```

---

## 环境变量配置

### 后端配置

| 变量名 | 说明 | 默认值 |
|--------|------|--------|
| `SPRING_PROFILES_ACTIVE` | 运行环境 | `dev` |
| `DB_PASSWORD` | 数据库密码 | - |
| `TRANSLATION_API_KEY` | Google Translate API 密钥 | - |

### 前端配置

| 变量名 | 说明 | 默认值 |
|--------|------|--------|
| `VITE_API_BASE_URL` | API 基础 URL | `/api` |

---

## 目录结构

```
Slovak-Web/
├── backend/                    # Spring Boot 后端
│   ├── src/main/java/com/spionsvet/
│   │   ├── config/             # 配置类
│   │   ├── controller/         # REST 控制器
│   │   ├── dto/                # 数据传输对象
│   │   ├── entity/             # JPA 实体
│   │   ├── repository/         # 数据访问层
│   │   ├── service/            # 业务逻辑层
│   │   └── util/               # 工具类
│   ├── src/main/resources/
│   │   ├── application.yml     # 主配置
│   │   ├── application-dev.yml  # 开发配置
│   │   └── logback-spring.xml  # 日志配置
│   ├── Dockerfile
│   └── pom.xml
│
├── frontend/                   # React 前端
│   ├── src/
│   │   ├── components/         # React 组件
│   │   ├── contexts/           # React Context
│   │   ├── pages/              # 页面组件
│   │   ├── services/           # API 客户端
│   │   └── types/              # TypeScript 类型
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── package.json
│   └── vite.config.ts
│
├── sql/
│   └── schema.sql              # 数据库初始化脚本
│
├── docker-compose.yml          # Docker Compose 配置
├── .dockerignore
└── README.md
```

---

## API 端点

### 认证 API

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/auth/login` | 用户登录 |
| POST | `/api/auth/logout` | 用户登出 |
| GET | `/api/auth/me` | 获取当前用户信息 |

### 产品 API

| 方法 | 端点 | 描述 |
|------|------|------|
| GET | `/api/products` | 获取产品列表（支持分页、搜索、筛选） |
| GET | `/api/products/{id}` | 获取产品详情 |
| GET | `/api/products/categories` | 获取所有分类 |
| POST | `/api/products/refresh` | 刷新产品数据（仅管理员） |

### 购物清单 API

| 方法 | 端点 | 描述 |
|------|------|------|
| GET | `/api/shopping-lists` | 获取用户的购物清单列表 |
| POST | `/api/shopping-lists` | 创建购物清单 |
| GET | `/api/shopping-lists/{id}` | 获取购物清单详情 |
| POST | `/api/shopping-lists/{id}/items` | 添加项目到清单 |
| PUT | `/api/shopping-lists/{id}/items/{itemId}` | 更新清单项目 |
| DELETE | `/api/shopping-lists/{id}/items/{itemId}` | 删除清单项目 |
| DELETE | `/api/shopping-lists/{id}` | 删除购物清单 |

### 提交 API

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/submissions` | 提交采购请求 |
| GET | `/api/submissions` | 获取用户的提交记录 |
| GET | `/api/submissions/{id}/download` | 下载提交文件 |
| GET | `/api/submissions/{id}` | 获取提交记录详情 |

### 管理员 API

| 方法 | 端点 | 描述 |
|------|------|------|
| GET | `/api/admin/submissions` | 获取所有提交记录（管理员） |
| GET | `/api/admin/submissions/{id}/download` | 下载提交文件（管理员） |
| GET | `/api/admin/users` | 获取所有用户 |
| GET | `/api/admin/users/{id}` | 获取用户详情 |
| POST | `/api/admin/users` | 创建用户 |
| PUT | `/api/admin/users/{id}` | 更新用户 |
| DELETE | `/api/admin/users/{id}` | 删除用户（软删除） |
| POST | `/api/admin/users/{id}/reset-password` | 重置用户密码 |
| POST | `/api/admin/users/{id}/toggle-lock` | 锁定/解锁用户 |

---

## 常见问题排查

### 1. 数据库连接失败

```bash
# 检查 MySQL 是否运行
docker ps | grep mysql

# 查看 MySQL 日志
docker-compose logs mysql

# 重启 MySQL
docker-compose restart mysql
```

### 2. 后端启动失败

```bash
# 检查端口占用
lsof -i :8080

# 查看后端日志
docker-compose logs backend

# 重新构建后端
docker-compose up -d --build backend
```

### 3. 前端无法连接后端 API

- 检查 `VITE_API_BASE_URL` 配置
- 确认后端服务正在运行
- 检查浏览器控制台网络请求

### 4. 产品爬取失败

- 确认网络可以访问 SpionSvet.sk
- 检查爬取间隔时间配置（5-10秒）
- 查看 `logs/spionsvet-all.log` 日志

### 5. 翻译功能不工作

- 配置 Google Translate API 密钥
- 或禁用翻译功能（显示原文）

---

## 安全建议

1. **修改默认密码**：首次登录后立即修改 admin 密码
2. **数据库密码**：使用强密码并存储在环境变量中
3. **HTTPS**：生产环境使用 HTTPS
4. **防火墙**：限制数据库端口访问
5. **备份**：定期备份数据库

---

## 日志文件

| 日志文件 | 说明 |
|----------|------|
| `logs/spionsvet-all.log` | 所有日志 |
| `logs/spionsvet-error.log` | 错误日志 |
| 控制台输出 | 开发环境实时日志 |

---

## 性能优化建议

1. **数据库索引**：已在 schema.sql 中创建必要索引
2. **前端缓存**：React Query 配置了 5 分钟缓存
3. **静态资源**：Nginx 配置了 1 年缓存
4. **分页查询**：所有列表接口支持分页

---

## 联系与支持

- 项目仓库：[GitHub URL]
- 问题反馈：通过 Issues 提交

---

## 许可证

Copyright © 2024 SpionSvet Team. All rights reserved.
