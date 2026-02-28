# 快速开始：SpionSvet.sk 产品爬取与采购清单系统

**功能分支**: `001-product-shopping`
**日期**: 2025-02-03

---

## 环境准备

### 系统要求

**后端开发环境**
- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- IDE: IntelliJ IDEA / Eclipse

**前端开发环境**
- Node.js 18+
- npm 或 yarn
- IDE: VS Code / WebStorm

---

## 数据库配置

### 1. 创建数据库

```bash
# 登录 MySQL
mysql -u root -p

# 在 MySQL 命令行中执行：
CREATE DATABASE spionsvet CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. 执行初始化脚本

```bash
# 从项目根目录执行
mysql -u root -p spionsvet < sql/schema.sql
```

### 3. 验证表创建

```bash
mysql -u root -p spionsvet
SHOW TABLES;
```

预期输出：
```
+-------------------------+
| Tables_in_spionsvet   |
+-------------------------+
| submission_records    |
| products              |
| shopping_list_items    |
| shopping_lists        |
| users                  |
+-------------------------+
```

---

## 后端配置

### 1. 配置文件

创建 `backend/src/main/resources/application-dev.yml`：

```yaml
server:
  port: 8080

spring:
  application:
    name: spionsvet-api

  datasource:
    url: jdbc:mysql://localhost:3306/spionsvet?useSSL=false&serverTimezone=UTC
    username: root
    password: your_password_here
    driver-class-name: com.mysql.cj.jdbc.Driver
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000

  jpa:
    hibernate:
      ddl-auto: update
      show-sql: true
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQL8Dialect
        format_sql: true

  security:
    user:
      name: admin
      password: "{noop}admin123"  # 开发环境临时密码

# Google Translate API 配置（需替换为实际 API Key）
google:
  translate:
    api-key: YOUR_GOOGLE_TRANSLATE_API_KEY
    target-language: zh-CN

# 文件上传配置
spring:
  servlet:
    multipart:
      max-file-size: 10MB
```

### 2. 启动后端

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

后端将在 http://localhost:8080 启动

### 3. 测试 API

```bash
# 健康检查
curl http://localhost:8080/actuator/health

# 登录测试（需要先创建用户）
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "admin123"}'
```

---

## 前端配置

### 1. 安装依赖

```bash
cd frontend
npm install
```

### 2. 配置 API 地址

创建 `frontend/src/config/api.ts`：

```typescript
export const API_BASE_URL = 'http://localhost:8080/api';

export const API_ENDPOINTS = {
  // 认证
  LOGIN: '/auth/login',
  LOGOUT: '/auth/logout',
  ME: '/auth/me',

  // 产品
  PRODUCTS: '/products',
  PRODUCT_CATEGORIES: '/products/categories',
  REFRESH_PRODUCTS: '/products/refresh',

  // 购物清单
  SHOPPING_LISTS: '/shopping-lists',

  // 采购提交
  SUBMISSIONS: '/submissions',

  // 管理员
  ADMIN_SUBMISSIONS: '/admin/submissions',
  ADMIN_USERS: '/admin/users',
};
```

### 3. 启动前端

```bash
cd frontend
npm start
```

前端将在 http://localhost:3000 启动

---

## 首次运行步骤

### 1. 初始化数据库

```bash
# 创建数据库并初始化
mysql -u root -p
CREATE DATABASE spionsvet CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
EXIT;

mysql -u root -p spionsvet < sql/schema.sql
```

### 2. 启动后端

```bash
cd backend
mvn spring-boot:run
```

### 3. 启动前端

```bash
cd frontend
npm start
```

### 4. 访问系统

1. 打开浏览器访问: http://localhost:3000
2. 使用默认管理员账号登录:
   - 用户名: `admin`
   - 密码: `admin123`
3. 首次使用后请修改管理员密码

---

## 开发工具推荐

### 后端
- **IntelliJ IDEA**: Java 开发 IDE
- **DataGrip**: 数据库管理工具
- **Postman**: API 测试工具

### 前端
- **VS Code**: React 开发 IDE
- **Chrome DevTools**: 浏览器调试

---

## 常见问题

### 后端启动失败

**问题**: `Access denied for user 'root'@'localhost'`

**解决**: 检查 MySQL 用户名密码，或使用有权限的用户

**问题**: `Communications link failure`

**解决**:
```bash
# 检查 MySQL 服务状态
sudo systemctl status mysql

# 启动 MySQL（如果未运行）
sudo systemctl start mysql
```

### 前端启动失败

**问题**: `EADDRINUSE: address already in use`

**解决**: 端口 3000 被占用
```bash
# 查找并终止占用端口的进程
lsof -ti:3000
kill -9 [PID]
```

### 数据库连接失败

**问题**: `Could not create connection to database server`

**解决**:
1. 检查 MySQL 服务是否运行
2. 检查 `application-dev.yml` 中的连接配置
3. 确认数据库 `spionsvet` 已创建

---

## 生产部署注意事项

### 安全配置

1. **修改默认密码**
   - 登录后立即修改管理员密码
   - 在 `application.yml` 中配置真实密码

2. **环境变量**
   - 使用环境变量存储敏感信息
   - 不要将 `application.yml` 包含真实密码提交到版本控制

3. **跨域配置**
   - 前端请求地址配置为生产环境后端地址

### 性能优化

1. **数据库连接池**
   - 根据并发量调整 `maximum-pool-size`

2. **缓存配置**
   - 启用产品列表缓存
   - 配置翻译结果缓存

---

## 故障排查

### 查看日志

```bash
# 后端日志
tail -f backend/logs/spring.log

# MySQL 慢查询日志
mysql> SHOW PROCESSLIST;
```

### 重置管理员密码

```sql
USE spionsvet;

UPDATE users
SET password = '$2a$10$...'
WHERE username = 'admin';
```

新密码使用 bcrypt 加密，可通过在线工具生成：https://bcrypt-generator.com/

---

## 相关链接

- 功能规格: [spec.md](spec.md)
- 实施计划: [plan.md](plan.md)
- 数据模型: [data-model.md](data-model.md)
