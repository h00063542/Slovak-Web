# 任务清单：SpionSvet.sk 产品爬取与采购清单系统

**输入来源**: `/specs/001-product-shopping/` 下的设计文档
**前提条件**: plan.md、spec.md、data-model.md、contracts/openapi.yaml、research.md、quickstart.md

**测试**: 功能规格中未明确要求测试，因此以下任务不包含测试任务。

**组织方式**: 任务按用户故事分组，以支持每个故事的独立实施和测试。

## 格式说明：`[ID] [P?] [Story?] 描述及文件路径`

- **[P]**: 可并行执行（不同文件，无依赖关系）
- **[Story]**: 任务所属的用户故事（US0、US1、US2、US3、US4、US5）
- 描述中包含准确的文件路径

## 路径约定

本项目为**前后端分离架构**的 Web 应用：
- **后端**: `backend/src/main/java/com/spionsvet/`、`backend/src/main/resources/`
- **前端**: `frontend/src/`
- **数据库**: `sql/`

---

## 第一阶段：项目初始化（共享基础设施）

**目标**: 项目结构和基础配置

- [X] T001 在 backend/ 目录下创建 Spring Boot 3.x 后端项目结构
- [X] T002 在 frontend/ 目录下创建 React 18+ 和 Vite 前端项目结构
- [X] T003 [P] 在 sql/schema.sql 创建数据库初始化脚本，包含 users、products、shopping_lists、shopping_list_items、submission_records 表
- [X] T004 [P] 配置 backend/pom.xml，添加 Spring Boot、Spring Security、JPA、MySQL、jsoup、Apache POI 依赖
- [X] T005 [P] 配置 frontend/package.json，添加 React、Ant Design、Axios、React Router、React Query 依赖
- [X] T006 [P] 在 backend/src/main/resources/ 创建 application.yml 和 application-dev.yml 配置文件
- [X] T007 [P] 在 frontend/ 创建 .env.development，配置 API_BASE_URL
- [X] T008 在 backend/src/main/java/com/spionsvet/ 创建主启动类 SpionSvetApplication.java
- [X] T009 [P] 在 frontend/ 创建 tsconfig.json

**检查点**: 项目结构和配置完成

---

## 第二阶段：基础设施（阻塞性前置条件）

**目标**: 所有用户故事开始前必须完成的核心基础设施

**⚠️ 关键**: 此阶段完成前，不能开始任何用户故事的实施

- [X] T010 在 backend/src/main/java/com/spionsvet/config/SecurityConfig.java 配置 Spring Security 框架
- [X] T011 [P] 在 SecurityConfig.java 配置 CORS 以允许前端请求
- [X] T012 [P] 在 application-dev.yml 配置 HikariCP 数据库连接池
- [X] T013 [P] 在 application-dev.yml 配置 JPA 实体基类和 Hibernate 方言设置
- [X] T014 [P] 在 backend/src/main/java/com/spionsvet/dto/ 创建基础 DTO 类（ApiResponse、Pagination）
- [X] T015 [P] 在 backend/src/main/java/com/spionsvet/config/GlobalExceptionHandler.java 创建全局异常处理器
- [X] T016 在 frontend/src/types/ 创建 TypeScript 类型定义目录结构
- [X] T017 [P] 在 frontend/src/services/api.ts 使用 Axios 实例创建前端 API 客户端基础配置
- [X] T018 [P] 在 frontend/src/contexts/AuthContext.tsx 创建前端认证上下文结构

**检查点**: 基础设施就绪 ✅ - 用户故事实施可以并行开始

---

## 第三阶段：用户故事 0 - 用户登录（优先级: P0）

**目标**: 用户可以使用用户名和密码登录系统

**独立测试**: 创建测试用户、成功登录、成功登出、验证会话已清除

### 用户故事 0 实施任务

- [X] T019 [P] [US0] 在 backend/src/main/java/com/spionsvet/entity/User.java 创建 User 实体，包含 username、password（bcrypt）、role、status、failedLoginAttempts、lockUntil、lastLoginTime 字段
- [X] T020 [P] [US0] 在 backend/src/main/java/com/spionsvet/repository/UserRepository.java 创建 UserRepository 接口，包含 findByUsername 和 findByUsernameAndStatusNot 方法
- [X] T021 [US0] 在 backend/src/main/java/com/spionsvet/service/UserService.java 实现 UserService，包含 login、logout、getCurrentUser 方法，以及账号锁定逻辑（5次失败锁定15分钟）
- [X] T022 [US0] 在 backend/src/main/java/com/spionsvet/service/AuthService.java 实现 AuthService，包含处理 BCrypt 密码验证的 authenticate 方法
- [X] T023 [US0] 在 backend/src/main/java/com/spionsvet/dto/auth/ 创建 LoginRequest 和 LoginResponse DTO
- [X] T024 [US0] 在 backend/src/main/java/com/spionsvet/controller/AuthController.java 实现 POST /api/auth/login 端点
- [X] T025 [US0] 在 AuthController.java 实现 POST /api/auth/logout 端点
- [X] T026 [US0] 在 AuthController.java 实现 GET /api/auth/me 端点
- [X] T027 [P] [US0] 在 frontend/src/types/ 创建 User TypeScript 接口（已包含在 index.ts）
- [X] T028 [P] [US0] 在 frontend/src/types/ 创建 LoginRequest 和 LoginResponse TypeScript 接口（已包含在 index.ts）
- [X] T029 [P] [US0] 在 frontend/src/services/api.ts 创建认证端点的 API 函数（login、logout、getCurrentUser）
- [X] T030 [US0] 在 frontend/src/contexts/AuthContext.tsx 实现 AuthProvider，包含 login、logout、用户状态管理
- [X] T031 [US0] 在 frontend/src/components/auth/ProtectedRoute.tsx 创建用于路由守卫的 ProtectedRoute 组件
- [X] T032 [US0] 在 frontend/src/pages/LoginPage.tsx 创建包含用户名/密码表单的 LoginPage
- [X] T033 [P] [US0] 在 frontend/src/components/layout/Header.tsx 创建显示用户信息和登出按钮的 Header 组件
- [X] T034 [US0] 在 frontend/src/components/layout/MainLayout.tsx 创建集成 Header 的 MainLayout 组件
- [X] T035 [US0] 在 frontend/src/App.tsx 配置 React Router，设置受保护路由

**检查点**: 用户故事 0 完成 ✅ - 用户可以登录/登出，会话已管理

---

## 第四阶段：用户故事 1 - 产品目录浏览（优先级: P1）🎯 MVP

**目标**: 用户可以浏览来自 SpionSvet.sk 的所有产品，支持双语名称显示、搜索和按分类筛选

**独立测试**: 成功爬取产品、在目录中双语显示、搜索功能正常、分类筛选正常、产品链接可点击打开新标签

### 用户故事 1 实施任务

- [ ] T036 [P] [US1] 在 backend/src/main/java/com/spionsvet/entity/Product.java 创建 Product 实体，包含 nameSk、nameCn、price、categoryPath（JSON）、attributes（JSON）、productUrl、imageUrl、stockStatus 字段
- [ ] T037 [P] [US1] 在 backend/src/main/java/com/spionsvet/repository/ProductRepository.java 创建 ProductRepository 接口，包含搜索和筛选方法
- [ ] T038 [P] [US1] 在 backend/src/main/java/com/spionsvet/util/Scraper.java 使用 jsoup 创建用于 HTML 解析的 Scraper 工具类
- [ ] T039 [P] [US1] 在 backend/src/main/java/com/spionsvet/service/TranslationService.java 使用 Google Translate API 创建带缓存的 TranslationService
- [ ] T040 [US1] 在 backend/src/main/java/com/spionsvet/service/ScrapingService.java 实现 ScrapingService，包含完整爬取逻辑、速率限制（5-10秒间隔）、重试机制（3次）
- [ ] T041 [US1] 在 backend/src/main/java/com/spionsvet/service/ProductService.java 实现 ProductService，包含产品列表（分页、搜索、筛选）、产品详情、分类列表方法
- [ ] T042 [US1] 在 backend/src/main/java/com/spionsvet/dto/product/ 创建 Product DTO（ProductResponse、CategoryResponse）
- [ ] T043 [US1] 在 backend/src/main/java/com/spionsvet/controller/ProductController.java 实现 GET /api/products 端点，支持分页、搜索、分类筛选
- [ ] T044 [US1] 在 ProductController.java 实现 GET /api/products/{id} 端点
- [ ] T045 [US1] 在 ProductController.java 实现 GET /api/products/categories 端点
- [ ] T046 [US1] 在 ProductController.java 实现 POST /api/products/refresh 端点（仅管理员），触发异步爬取
- [ ] T047 [P] [US1] 在 frontend/src/types/product.ts 创建 Product 和 Category TypeScript 接口
- [ ] T048 [P] [US1] 在 frontend/src/services/api.ts 创建产品端点的 API 函数
- [ ] T049 [US1] 在 frontend/src/components/products/ProductCard.tsx 创建 ProductCard 组件，显示双语名称、价格、分类、图片、产品链接（可点击）
- [ ] T050 [US1] 在 frontend/src/components/products/ProductList.tsx 创建 ProductList 组件，包含分页、搜索框、分类筛选器
- [ ] T051 [US1] 在 frontend/src/components/products/ProductDetailModal.tsx 创建 ProductDetailModal，显示完整产品详情和属性
- [ ] T052 [US1] 在 frontend/src/pages/ProductCatalogPage.tsx 创建集成 ProductList 的 ProductCatalogPage

**检查点**: 用户故事 1 完成 - MVP 可交付，用户可以浏览产品

---

## 第五阶段：用户故事 2 - 采购清单创建（优先级: P2）

**目标**: 用户可以创建购物清单，添加带有属性/数量/备注的产品，提交前可编辑项目

**独立测试**: 创建购物清单、添加多个不同属性/数量/备注的产品、编辑项目、删除项目、查看清单摘要

### 用户故事 2 实施任务

- [ ] T053 [P] [US2] 在 backend/src/main/java/com/spionsvet/entity/ShoppingList.java 创建 ShoppingList 实体，包含 name、userId、items（OneToMany）字段
- [ ] T054 [P] [US2] 在 backend/src/main/java/com/spionsvet/entity/ShoppingListItem.java 创建 ShoppingListItem 实体，包含 shoppingListId、productId、selectedAttributes、quantity、notes 字段
- [ ] T055 [P] [US2] 在 backend/src/main/java/com/spionsvet/repository/ShoppingListRepository.java 创建 ShoppingListRepository 接口
- [ ] T056 [P] [US2] 在 backend/src/main/java/com/spionsvet/repository/ShoppingListItemRepository.java 创建 ShoppingListItemRepository 接口
- [ ] T057 [US2] 在 backend/src/main/java/com/spionsvet/service/ShoppingListService.java 实现 ShoppingListService，包含清单和项目的 CRUD 操作、所有权验证
- [ ] T058 [US2] 在 backend/src/main/java/com/spionsvet/dto/shoppingList/ 创建 ShoppingList DTO
- [ ] T059 [US2] 在 backend/src/main/java/com/spionsvet/controller/ShoppingListController.java 实现 GET /api/shopping-lists 端点（当前用户的清单）
- [ ] T060 [US2] 在 ShoppingListController.java 实现 POST /api/shopping-lists 端点
- [ ] T061 [US2] 在 ShoppingListController.java 实现 GET /api/shopping-lists/{id} 端点，包含项目
- [ ] T062 [US2] 在 ShoppingListController.java 实现 POST /api/shopping-lists/{id}/items 端点
- [ ] T063 [US2] 在 ShoppingListController.java 实现 PUT /api/shopping-lists/{id}/items/{itemId} 端点
- [ ] T064 [US2] 在 ShoppingListController.java 实现 DELETE /api/shopping-lists/{id}/items/{itemId} 端点
- [ ] T065 [P] [US2] 在 frontend/src/types/shoppingList.ts 创建 ShoppingList 和 ShoppingListItem TypeScript 接口
- [ ] T066 [P] [US2] 在 frontend/src/services/api.ts 创建购物清单端点的 API 函数
- [ ] T067 [US2] 在 frontend/src/components/shoppingLists/AddProductModal.tsx 创建 AddProductModal，包含属性选择、数量输入、备注输入
- [ ] T068 [US2] 在 frontend/src/components/shoppingLists/ShoppingListDetail.tsx 创建 ShoppingListDetail 组件，显示所有项目并支持编辑/删除
- [ ] T069 [US2] 在 frontend/src/components/shoppingLists/ShoppingListList.tsx 创建 ShoppingListList 组件，显示用户的所有清单
- [ ] T070 [US2] 在 frontend/src/pages/ShoppingListPage.tsx 创建集成列表和详情视图的 ShoppingListPage

**检查点**: 用户故事 2 完成 - 用户可以创建和管理购物清单

---

## 第六阶段：用户故事 3 - 采购请求提交（优先级: P3）

**目标**: 用户可以将购物清单提交为采购请求，并下载 Excel/CSV 文档

**独立测试**: 创建购物清单、提交采购请求、下载 Excel/CSV、验证所有数据已包含

### 用户故事 3 实施任务

- [ ] T071 [P] [US3] 在 backend/src/main/java/com/spionsvet/entity/SubmissionRecord.java 创建 SubmissionRecord 实体，包含 referenceId、name、userId、itemCount、jsonData（JSON）字段
- [ ] T072 [P] [US3] 在 backend/src/main/java/com/spionsvet/repository/SubmissionRepository.java 创建 SubmissionRepository 接口
- [ ] T073 [P] [US3] 在 backend/src/main/java/com/spionsvet/util/ExcelExporter.java 使用 Apache POI 创建 ExcelExporter 工具类
- [ ] T074 [US3] 在 backend/src/main/java/com/spionsvet/service/SubmissionService.java 实现 SubmissionService，包含提交逻辑、参考 ID 生成（PR-YYYYMMDD-XXX）、Excel/CSV 生成
- [ ] T075 [US3] 在 backend/src/main/java/com/spionsvet/dto/submission/ 创建 Submission DTO
- [ ] T076 [US3] 在 backend/src/main/java/com/spionsvet/controller/SubmissionController.java 实现 POST /api/submissions 端点
- [ ] T077 [US3] 在 SubmissionController.java 实现 GET /api/submissions 端点（当前用户的提交记录）
- [ ] T078 [US3] 在 SubmissionController.java 实现 GET /api/submissions/{id}/download 端点，返回文件流
- [ ] T079 [P] [US3] 在 frontend/src/types/submission.ts 创建 Submission TypeScript 接口
- [ ] T080 [P] [US3] 在 frontend/src/services/api.ts 创建提交端点的 API 函数
- [ ] T081 [US3] 在 frontend/src/components/shoppingLists/ConfirmSubmitModal.tsx 创建 ConfirmSubmitModal，显示清单摘要供最终确认
- [ ] T082 [US3] 更新 frontend/src/components/shoppingLists/ShoppingListDetail.tsx，添加提交按钮和确认流程

**检查点**: 用户故事 3 完成 - 用户可以提交采购请求

---

## 第七阶段：用户故事 4 - 后台管理（优先级: P4）

**目标**: 管理员可以查看所有已提交的采购清单、下载文档、搜索/筛选提交记录

**独立测试**: 提交采购请求、以管理员身份登录、查看所有提交记录、下载文档、按参考 ID 搜索

### 用户故事 4 实施任务

- [ ] T083 [US4] 在 backend/src/main/java/com/spionsvet/service/SubmissionService.java 实现 getSubmissionsForAdmin 方法，支持分页、日期筛选、参考 ID 搜索
- [ ] T084 [US4] 在 backend/src/main/java/com/spionsvet/controller/AdminController.java 实现 GET /api/admin/submissions 端点，支持筛选
- [ ] T085 [US4] 在 AdminController.java 实现 GET /api/admin/submissions/{id}/download 端点
- [ ] T086 [P] [US4] 在 frontend/src/services/api.ts 创建管理员提交端点的 API 函数
- [ ] T087 [US4] 在 frontend/src/components/admin/SubmissionList.tsx 创建管理员的 SubmissionList 组件，支持筛选
- [ ] T088 [US4] 在 frontend/src/components/admin/SubmissionDetail.tsx 创建 SubmissionDetail 组件，显示完整提交数据
- [ ] T089 [US4] 在 frontend/src/App.tsx 添加管理员路由保护到提交组件

**检查点**: 用户故事 4 完成 - 管理员可以管理提交记录

---

## 第八阶段：用户故事 5 - 用户管理（优先级: P4）

**目标**: 管理员可以创建、编辑、删除用户，分配角色

**独立测试**: 以管理员身份登录、创建新用户、编辑用户角色、删除用户（软删除）、验证删除后用户无法登录

### 用户故事 5 实施任务

- [ ] T090 [US5] 在 backend/src/main/java/com/spionsvet/service/AdminService.java 实现 createUser、updateUser、deleteUser（软删除）方法
- [ ] T091 [US5] 在 backend/src/main/java/com/spionsvet/controller/AdminController.java 实现 GET /api/admin/users 端点
- [ ] T092 [US5] 在 AdminController.java 实现 POST /api/admin/users 端点
- [ ] T093 [US5] 在 AdminController.java 实现 PUT /api/admin/users/{id} 端点
- [ ] T094 [US5] 在 AdminController.java 实现 DELETE /api/admin/users/{id} 端点（软删除）
- [ ] T095 [P] [US5] 在 frontend/src/services/api.ts 创建管理员用户端点的 API 函数
- [ ] T096 [US5] 在 frontend/src/components/admin/UserList.tsx 创建显示所有用户的 UserList 组件
- [ ] T097 [US5] 在 frontend/src/components/admin/UserForm.tsx 创建用于创建/编辑用户的 UserForm 组件
- [ ] T098 [US5] 在 frontend/src/pages/AdminDashboardPage.tsx 创建 AdminDashboardPage，包含提交记录和用户的标签页

**检查点**: 用户故事 5 完成 - 管理员可以管理用户

---

## 第九阶段：优化与跨域关注点

**目标**: 影响多个用户故事的改进

- [ ] T099 [P] 在 frontend/src/locales/ 添加所有前端文本的中文翻译
- [ ] T100 [P] 在 frontend/src/components/ErrorBoundary.tsx 添加错误边界组件
- [ ] T101 [P] 在所有前端组件中添加加载状态和骨架屏
- [ ] T102 为所有前端页面添加响应式设计以支持移动设备
- [ ] T103 在 frontend/src/components/products/ProductCard.tsx 使用懒加载优化产品图片
- [ ] T104 在 frontend/src/components/products/ProductList.tsx 为搜索输入添加请求防抖
- [ ] T105 在 backend/src/main/resources/logback-spring.xml 添加基于文件的日志配置
- [ ] T106 运行数据库架构验证，对照 sql/schema.sql
- [ ] T107 验证 quickstart.md 设置说明正确运行
- [ ] T108 在仓库根目录创建 Docker 配置文件（Dockerfile、docker-compose.yml）

**检查点**: 所有优化完成，系统可部署

---

## 依赖关系与执行顺序

### 阶段依赖

```
第一阶段（项目初始化）
    ↓
第二阶段（基础设施）← 阻塞所有用户故事
    ↓
    ├─→ 第三阶段（US0 - 登录）[P0]
    ├─→ 第四阶段（US1 - 产品）[P1] 🎯 MVP
    ├─→ 第五阶段（US2 - 购物清单）[P2]
    ├─→ 第六阶段（US3 - 提交）[P3]
    ├─→ 第七阶段（US4 - 后台管理）[P4]
    └─→ 第八阶段（US5 - 用户管理）[P4]
    ↓
第九阶段（优化）
```

### 用户故事依赖

- **US0 (P0)**: 可在基础设施完成后开始 - 无其他故事依赖（大多数功能的前提）
- **US1 (P1)**: 可在基础设施完成后开始 - 无其他故事依赖（但需要 US0 才能登录访问）
- **US2 (P2)**: 可在基础设施 + US1 完成后开始 - 依赖 Product 实体和产品目录
- **US3 (P3)**: 可在基础设施 + US2 完成后开始 - 依赖 ShoppingList 实体
- **US4 (P4)**: 可在基础设施 + US3 完成后开始 - 依赖 SubmissionRecord 实体
- **US5 (P4)**: 可在基础设施 + US0 完成后开始 - 依赖 User 实体和认证

**关键路径**: 项目初始化 → 基础设施 → US0 → US1 → US2 → US3 → US4

### 各用户故事内部顺序

1. 实体 → 仓储 → 服务 → 控制器（后端）
2. 类型 → API 函数 → 组件 → 页面（前端）
3. 标记为 [P] 的并行任务可同时执行

### 并行执行机会

**第一阶段内**: T003、T004、T005、T006、T007、T009 可并行执行

**第二阶段内**: T011、T012、T013、T014、T015、T017 可并行执行（T010 之后）

**US0 内**: T019-T020、T027-T028-T033 可并行执行

**US1 内**: T036-T037、T038-T039、T047-T048 可并行执行

**US2 内**: T053-T054-T055-T056、T065-T066 可并行执行

**US3 内**: T071-T072-T073、T079-T080 可并行执行

**跨故事**（基础设施完成后）:
- US1 可与 US0 并行开始（不同实体）
- US5 可与 US1 并行开始（仅依赖 User 实体）

---

## 并行执行示例：用户故事 1

```bash
# 同时启动所有实体/仓储任务：
任务 T036: "创建 Product 实体..."
任务 T037: "创建 ProductRepository..."

# 同时启动所有工具/服务任务：
任务 T038: "创建 Scraper 工具类..."
任务 T039: "创建 TranslationService..."

# 同时启动前端类型/API 任务：
任务 T047: "创建 Product TypeScript 接口..."
任务 T048: "创建产品 API 函数..."
```

---

## 实施策略

### MVP 优先（仅用户故事 1）🎯

1. 完成第一阶段：项目初始化（T001-T009）
2. 完成第二阶段：基础设施（T010-T018）- 关键
3. 完成第三阶段：用户故事 0（T019-T035）- 需要登录
4. 完成第四阶段：用户故事 1（T036-T052）- 产品目录
5. **暂停并验证**: 独立测试产品浏览功能
6. 部署/演示 MVP

**MVP 可交付内容**: 用户可以登录并浏览产品，支持双语显示、搜索和筛选

### 增量交付

| 迭代 | 新增用户故事 | 交付价值 |
|------|-------------|----------|
| 1 | 项目初始化 + 基础设施 | 基础设施就绪 |
| 2 | + US0（登录） | 认证功能正常 |
| 3 | + US1（产品） | **MVP** - 产品目录 |
| 4 | + US2（购物清单） | 用户可创建清单 |
| 5 | + US3（提交） | 用户可提交请求 |
| 6 | + US4（后台管理） | 管理员可查看提交 |
| 7 | + US5（用户管理） | 完整系统管理 |
| 8 | 优化 | 生产就绪 |

### 团队并行策略

基础设施完成后，2-3 名开发人员：

**开发者 A（后端）**: US0（认证）→ US1（爬取）→ US3（提交）
**开发者 B（前端）**: US0（登录）→ US1（目录）→ US2（购物清单）
**开发者 C（全栈）**: US2（清单服务）→ US4（管理员）→ US5（用户管理）

---

## 任务汇总

| 阶段 | 任务数 | 任务 ID |
|------|--------|---------|
| 第一阶段：项目初始化 | 9 | T001-T009 |
| 第二阶段：基础设施 | 9 | T010-T018 |
| 第三阶段：US0（登录） | 17 | T019-T035 |
| 第四阶段：US1（产品）🎯 | 17 | T036-T052 |
| 第五阶段：US2（购物清单） | 18 | T053-T070 |
| 第六阶段：US3（提交） | 12 | T071-T082 |
| 第七阶段：US4（后台管理） | 7 | T083-T089 |
| 第八阶段：US5（用户管理） | 9 | T090-T098 |
| 第九阶段：优化 | 10 | T099-T108 |
| **总计** | **108** | |

**并行任务**: 35 个标记为 [P] 的任务可在其阶段内并行执行
**关键路径**: MVP 约 65 个顺序任务（项目初始化 → 基础设施 → US0 → US1）

---

## 说明

- [P] 任务 = 不同文件，阶段内无阻塞依赖
- [US#] 标签将任务映射到特定用户故事以实现可追溯性
- 每个用户故事应可独立完成和测试
- 每个任务或逻辑组完成后提交代码
- 在任何检查点暂停以独立验证故事
- 根据项目宪章要求，所有输出和注释必须使用中文
- 后端使用 Java 17+、Spring Boot 3.x
- 前端使用 React 18+、Ant Design
- 数据库使用 MySQL 8.0+，配合 HikariCP 连接池
