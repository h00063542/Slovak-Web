# 实施计划：SpionSvet.sk 产品爬取与采购清单系统

**分支**: `001-product-shopping` | **日期**: 2025-02-03 | **规格**: [spec.md](spec.md)
**输入**: 来自 `/specs/001-product-shopping/spec.md` 的功能规格说明

## Summary

开发一个内部采购管理系统，从斯洛伐克电商网站 SpionSvet.sk 爬取产品信息，提供双语（斯洛伐克语/中文）产品目录，支持用户创建和管理采购清单，并生成 Excel/CSV 格式的采购请求文档。系统包含用户认证、产品爬取、清单管理、管理员后台和用户管理等功能。

**技术方案**：Java 后端 + React 前端 + MySQL 数据库，使用 AI API 进行产品翻译，采用保守爬取策略（5-10 秒间隔）。

## Technical Context

**语言/版本**: Java 17+ (后端), React 18+ (前端), MySQL 8.0+
**主要依赖**:
- 后端: Spring Boot, Spring Security, Hibernate/JPA, jsoup (HTML 爬取), Apache POI (Excel 导出), OkHttp (HTTP 客户端)
- 前端: React, Ant Design, Axios, React Router
- 翻译: Google Translate API / DeepL API
**存储**: MySQL (本地数据库)
**测试**: JUnit 5, Mockito, Jest, React Testing Library
**目标平台**: Linux 服务器 (后端), 现代浏览器 (前端)
**项目类型**: Web 应用 (前后端分离)
**性能目标**:
- 产品目录查询响应 < 5 秒
- 支持 1,000+ 产品目录
- 10-50 并发用户
- 爬取操作: 1-3 小时完成全量刷新
**约束**:
- 爬取速率: 5-10 秒间隔（保守策略）
- 会话有效期: 8 小时
- 登录失败锁定: 5 次失败锁定 15 分钟
- 翻译覆盖率: 90%+
**规模/范围**:
- 6 个用户故事（P0-P4）
- 32 个功能需求
- 6 个核心实体
- 预计 1,000+ 产品，10-50 用户

## Constitution Check

*关卡: 必须在 Phase 0 研究前通过。Phase 1 设计后重新检查。*

| 原则 | 要求 | 状态 |
|------|------|------|
| **设计/注释输出语言** | 所有设计输出都为中文 | ✅ 符合 |
| **技术选型** | 后端 Java，前端 React，数据库 MySQL | ✅ 符合 |
| **测试优先** | [如有 TDD 要求] | ⚠️ 需在实施时确认测试策略 |
| **集成测试** | [如有集成测试要求] | ⚠️ 需在实施时确认集成测试范围 |

**结论**: ✅ 通过 - 技术选型与项目宪章一致，无违规项

## Project Structure

### Documentation (this feature)

```text
specs/001-product-shopping/
├── plan.md              # 本文件
├── research.md          # Phase 0 输出
├── data-model.md        # Phase 1 输出
├── quickstart.md        # Phase 1 输出
├── contracts/           # Phase 1 输出 (API 契约)
└── tasks.md             # Phase 2 输出 (由 /speckit.tasks 生成)
```

### Source Code (repository root)

```text
# 前后端分离架构
backend/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── spionsvet/
│   │   │           ├── SpionSvetApplication.java    # Spring Boot 启动类
│   │   │           ├── controller/               # REST API 控制器
│   │   │           │   ├── AuthController.java
│   │   │           │   ├── ProductController.java
│   │   │           │   ├── ShoppingListController.java
│   │   │           │   ├── SubmissionController.java
│   │   │           │   └── AdminController.java
│   │   │           ├── service/                   # 业务逻辑层
│   │   │           │   ├── UserService.java
│   │   │           │   ├── ProductService.java
│   │   │           │   ├── ScrapingService.java
│   │   │           │   ├── TranslationService.java
│   │   │           │   ├── ShoppingListService.java
│   │   │           │   └── AdminService.java
│   │   │           ├── repository/                # 数据访问层
│   │   │           │   ├── UserRepository.java
│   │   │           │   ├── ProductRepository.java
│   │   │           │   ├── ShoppingListRepository.java
│   │   │           │   └── SubmissionRepository.java
│   │   │           ├── entity/                    # JPA 实体
│   │   │           │   ├── User.java
│   │   │           │   ├── Product.java
│   │   │           │   ├── ShoppingList.java
│   │   │           │   ├── ShoppingListItem.java
│   │   │           │   └── SubmissionRecord.java
│   │   │           ├── dto/                      # 数据传输对象
│   │   │           ├── config/                   # Spring 配置
│   │   │           │   ├── SecurityConfig.java
│   │   │           │   ├── DatabaseConfig.java
│   │   │           │   └── TranslationConfig.java
│   │   │           └── util/                     # 工具类
│   │   │               ├── ExcelExporter.java
│   │   │               └── Scraper.java
│   │   └── resources/
│   │       ├── application.yml                  # Spring 配置
│   │       └── application-dev.yml
│   └── tests/
│       └── java/

frontend/
├── src/
│   ├── components/
│   │   ├── auth/                   # 认证组件
│   │   │   ├── LoginForm.tsx
│   │   │   └── ProtectedRoute.tsx
│   │   ├── products/               # 产品相关组件
│   │   │   ├── ProductList.tsx
│   │   │   ├── ProductCard.tsx
│   │   │   └── ProductDetailModal.tsx
│   │   ├── shoppingLists/           # 购物清单组件
│   │   │   ├── ShoppingListList.tsx
│   │   │   ├── ShoppingListDetail.tsx
│   │   │   ├── AddProductModal.tsx
│   │   │   └── ConfirmSubmitModal.tsx
│   │   ├── admin/                  # 管理员组件
│   │   │   ├── SubmissionList.tsx
│   │   │   ├── SubmissionDetail.tsx
│   │   │   ├── UserList.tsx
│   │   │   └── UserForm.tsx
│   │   └── layout/                 # 布局组件
│   │       ├── MainLayout.tsx
│   │       └── Header.tsx
│   ├── pages/                       # 页面
│   │   ├── LoginPage.tsx
│   │   ├── ProductCatalogPage.tsx
│   │   ├── ShoppingListPage.tsx
│   │   ├── SubmissionConfirmPage.tsx
│   │   ├── AdminDashboardPage.tsx
│   │   └── UserManagePage.tsx
│   ├── services/
│   │   └── api.ts                  # API 客户端
│   ├── types/                       # TypeScript 类型
│   ├── hooks/                       # 自定义 Hooks
│   └── utils/                       # 工具函数
└── tests/
    └── __tests__/

sql/
└── schema.sql                          # 数据库初始化脚本
```

**Structure Decision**: 采用前后端分离架构，后端使用 Spring Boot 构建 RESTful API，前端使用 React + Ant Design 构建用户界面。目录结构遵循 Java 和 React 的标准项目布局。

## Complexity Tracking

> **仅在宪章检查有违规需要时填写**

无违规项 - 无需justify

---

## Phase 0: 研究与决策

### 研究任务

1. **SpionSvet.sk 网站结构分析**
   - 目标: 了解网站产品页面结构、分类层次、数据字段
   - 交付: 网站结构文档、爬取策略

2. **Google/DeepL 翻译 API 对比**
   - 目标: 选择最适合的翻译服务
   - 交付: API 选择决策（已明确使用 AI 翻译）

3. **Spring Boot + MySQL 最佳实践**
   - 目标: 确定项目架构和配置
   - 交付: 技术栈配置方案

4. **Apache POI / EasyExcel 对比**
   - 目标: 选择 Excel 导出库
   - 交付: Excel 导出方案

5. **jsoup 爬虫最佳实践**
   - 目标: 确定爬虫实现方式
   - 交付: 爬虫设计方案

### 研究结果

#### 决策 1: 翻译服务选择
**决策**: 使用 Google Translate API
**理由**: 稳定可靠、支持斯洛伐克语、API 文档完善、价格合理
**其他选项**: DeepL API（更贵但质量更高）、自建翻译（成本高）

#### 决策 2: Excel 导出库
**决策**: Apache POI (推荐 EasyExcel 作为辅助)
**理由**: 成熟稳定、Spring 生态集成好、社区活跃
**其他选项**: FastExcel (更轻量但功能较少)

#### 决策 3: 爬虫实现
**决策**: jsoup + OkHttp + 异步任务
**理由**: jsoup 适合 HTML 解析，OkHttp 可配置请求头和超时，异步任务支持长时间爬取
**其他选项**: Selenium (过重)、Scrapy (Python 生态不适合)

#### 决策 4: 后端框架
**决策**: Spring Boot 3.x + Spring Security + Spring Data JPA
**理由**: 符合宪章要求、生态完善、快速开发
**其他选项**: Quarkus (更轻量但生态较小)

#### 决策 5: 前端状态管理
**决策**: React Query (TanStack Query) + Context API
**理由**: React Query 优雅处理服务端状态，Context API 管理全局状态，无需 Redux
**其他选项**: Redux (复杂度高)、Zustand (额外依赖)

---

## Phase 1: 设计与契约

### 1.1 数据模型 (data-model.md)

#### 实体关系图

```
User (1) ----<→ (N) ShoppingList (1) ----<→ (N) ShoppingListItem
  |                                                       |
  |                                                       |
  |                                                   (N) Product
  |                                                       |
  v                                                       v
SubmissionRecord (N) ----<→ (N) Product
```

#### 实体定义

**User (用户)**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| username | String | 用户名（唯一） |
| password | String | 密码（bcrypt 加密） |
| role | Enum | 角色（USER, ADMIN） |
| status | Enum | 状态（ACTIVE, LOCKED, DELETED） |
| lastLoginTime | LocalDateTime | 最后登录时间 |
| createdAt | LocalDateTime | 创建时间 |

**Product (产品)**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| nameSk | String | 产品名称（斯洛伐克语） |
| nameCn | String | 产品名称（中文翻译） |
| price | BigDecimal | 价格（欧元） |
| categoryPath | String | 分类路径（JSON: 斯语+中文） |
| attributes | String | 可选属性（JSON） |
| productUrl | String | 产品 URL |
| imageUrl | String | 产品图片 URL |
| stockStatus | String | 库存状态 |
| lastUpdated | LocalDateTime | 最后更新时间 |
| createdAt | LocalDateTime | 创建时间 |

**ShoppingList (购物清单)**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| name | String | 清单名称（可自定义） |
| userId | Long | 关联用户 |
| items | List<ShoppingListItem> | 清单项目 |
| createdAt | LocalDateTime | 创建时间 |
| updatedAt | LocalDateTime | 最后修改时间 |

**ShoppingListItem (清单项目)**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| shoppingListId | Long | 关联清单 |
| productId | Long | 关联产品 |
| selectedAttributes | String | 所选属性 |
| quantity | Integer | 数量 |
| notes | String | 用户备注 |

**SubmissionRecord (提交记录)**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| referenceId | String | 唯一参考 ID |
| name | String | 清单名称 |
| userId | Long | 提交用户 |
| itemCount | Integer | 产品数量 |
| jsonData | String | 完清单数据（JSON） |
| submittedAt | LocalDateTime | 提交时间 |

### 1.2 API 契约 (contracts/)

#### REST API 端点

**认证相关**
```
POST   /api/auth/login          # 用户登录
POST   /api/auth/logout         # 用户登出
GET    /api/auth/me             # 获取当前用户信息
```

**产品相关**
```
GET    /api/products            # 获取产品列表（分页、筛选、搜索）
GET    /api/products/{id}        # 获取产品详情
POST   /api/products/refresh     # 刷新产品数据（管理员）
GET    /api/products/categories # 获取分类列表
```

**购物清单相关**
```
GET    /api/shopping-lists             # 获取当前用户的购物清单列表
POST   /api/shopping-lists             # 创建新购物清单
GET    /api/shopping-lists/{id}        # 获取购物清单详情
PUT    /api/shopping-lists/{id}        # 更新购物清单
DELETE /api/shopping-lists/{id}        # 删除购物清单
POST   /api/shopping-lists/{id}/items  # 添加产品到清单
PUT    /api/shopping-lists/{id}/items/{itemId}  # 更新清单项目
DELETE /api/shopping-lists/{id}/items/{itemId}  # 删除清单项目
```

**采购提交相关**
```
POST   /api/submissions                  # 提交采购请求
GET    /api/submissions                  # 获取当前用户的提交记录
GET    /api/submissions/{id}             # 获取提交详情
GET    /api/submissions/{id}/download     # 下载采购文档（Excel/CSV）
```

**管理员功能**
```
GET    /api/admin/submissions           # 获取所有提交记录（管理员）
GET    /api/admin/submissions/{id}/download  # 重新下载文档
GET    /api/admin/users                   # 获取用户列表
POST   /api/admin/users                   # 创建用户
PUT    /api/admin/users/{id}              # 更新用户
DELETE /api/admin/users/{id}              # 删除用户（软删除）
```

### 1.3 快速开始 (quickstart.md)

#### 环境准备

**后端环境**
- Java 17+
- Maven 3.6+
- MySQL 8.0+

**前端环境**
- Node.js 18+
- npm 或 yarn

**数据库初始化**
```bash
# 创建数据库
mysql -u root -p
CREATE DATABASE spionsvet CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 执行初始化脚本
mysql -u root -p spionsvet < sql/schema.sql
```

**后端启动**
```bash
cd backend
# 配置 application.yml（数据库连接等）
mvn spring-boot:run
```

**前端启动**
```bash
cd frontend
npm install
npm start
```

#### 数据库连接配置

```yaml
# backend/src/main/resources/application-dev.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/spionsvet?useSSL=false&serverTimezone=UTC
    username: root
    password: [你的密码]
    driver-class-name: com.mysql.cj.jdbc.Driver
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
```

---

## Phase 2: 实施任务概览

> 详细任务由 `/speckit.tasks` 生成

### 任务分解（按优先级）

**P0 - 用户认证 (FR-001 至 FR-006)**
- 实现用户登录/登出
- 实现 JWT 或 Session 认证
- 实现角色权限控制
- 实现登录失败锁定

**P1 - 产品爬取 (FR-007 至 FR-010, FR-018 至 FR-022)**
- 实现 SpionSvet.sk 网站爬虫
- 实现产品数据存储
- 实现翻译服务集成
- 实现产品搜索和筛选

**P2 - 购物清单 (FR-011 至 FR-017, FR-023)**
- 实现购物清单 CRUD
- 实现清单项目管理
- 实现清单编辑功能
- 实现清单确认流程

**P3 - 采购提交 (FR-016, FR-017)**
- 实现 Excel/CSV 导出
- 实现提交记录保存

**P4 - 管理员功能 (FR-024 至 FR-032)**
- 实现提交记录查询
- 实现用户管理功能
- 实现权限控制

### 关键技术点

1. **爬虫**: jsoup 解析 HTML，处理反爬机制
2. **翻译**: Google/DeepL API 集成，缓存策略
3. **认证**: Spring Security + JWT/Session
4. **导出**: Apache POI 生成 Excel/CSV
5. **异步任务**: 爬取作为后台任务执行
6. **并发控制**: MySQL 连接池配置

---

## 附录

### 相关文档
- 功能规格: [spec.md](spec.md)
- 数据模型: [data-model.md](data-model.md) - Phase 1 生成
- API 契约: [contracts/](contracts/) - Phase 1 生成
- 快速开始: [quickstart.md](quickstart.md) - Phase 1 生成
- 研究文档: [research.md](research.md) - Phase 0 生成

### 下一步
运行 `/speckit.tasks` 生成详细任务分解
