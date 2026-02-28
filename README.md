# SpionSvet 产品采购系统

一个用于从斯洛伐克电商网站 SpionSvet.sk 爬取产品信息、创建购物清单并生成采购请求的 Web 应用。

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-green)
![React](https://img.shields.io/badge/React-18-blue)
![TypeScript](https://img.shields.io/badge/TypeScript-5-blue)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue)

## 功能特性

- 🔐 **用户认证** - 支持管理员和普通用户角色，BCrypt 密码加密
- 📦 **产品目录** - 双语显示（斯洛伐克语/中文），支持搜索和分类筛选
- 🛒 **购物清单** - 添加产品、选择属性、设置数量和备注
- 📄 **采购导出** - 生成 Excel/CSV 格式的采购请求文档
- 👥 **后台管理** - 管理员可查看所有提交记录、管理用户
- 🌐 **Web 爬虫** - 自动爬取 SpionSvet.sk 产品信息（保守爬取策略）

## 技术栈

### 后端
- Java 17
- Spring Boot 3.2
- Spring Security + Session 认证
- Spring Data JPA + Hibernate
- MySQL 8.0
- jsoup (HTML 解析)
- Apache POI (Excel 导出)
- Google Translate API (翻译)

### 前端
- React 18
- TypeScript
- Vite
- Ant Design 5
- React Query (状态管理)
- React Router
- Axios

## 快速开始

### 使用 Docker Compose（推荐）

```bash
# 克隆项目
git clone <repository-url>
cd Slovak-Web

# 启动所有服务
docker-compose up -d

# 访问应用
# 前端: http://localhost:3000
# 后端: http://localhost:8080/api
```

### 开发模式

详见 [部署文档](DEPLOYMENT.md)。

## 默认账户

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | `admin` | `admin123` |

## 项目结构

```
Slovak-Web/
├── backend/          # Spring Boot 后端
├── frontend/         # React 前端
├── sql/              # 数据库脚本
└── docker-compose.yml
```

## 文档

- [环境依赖配置](SETUP.md) - 安装和配置前置依赖
  - [macOS 专项指南](SETUP-MAC.md) - macOS 详细配置说明
- [部署与启动文档](DEPLOYMENT.md) - 启动和部署应用
- [API 文档](specs/001-product-shopping/contracts/openapi.yaml)
- [功能规格说明](specs/001-product-shopping/spec.md)

## 开发路线图

- [x] Phase 1: 项目初始化
- [x] Phase 2: 基础设施
- [x] Phase 3: 用户认证
- [x] Phase 4: 产品目录
- [x] Phase 5: 购物清单
- [x] Phase 6: 采购提交
- [x] Phase 7: 后台管理
- [x] Phase 8: 用户管理
- [x] Phase 9: 优化部署

## 许可证

Copyright © 2024 SpionSvet Team. All rights reserved.
使用开发模式启动前后台