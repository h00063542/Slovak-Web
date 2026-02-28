# 研究文档：SpionSvet.sk 产品爬取与采购清单系统

**功能分支**: `001-product-shopping`
**日期**: 2025-02-03

---

## 研究任务 1: SpionSvet.sk 网站结构分析

### 目标
了解网站产品页面结构、分类层次、数据字段，确定爬取策略。

### 网站基本信息
- **URL**: https://www.spionsvet.sk/
- **类型**: 电商网站（间谍/安防设备）
- **语言**: 斯洛伐克语
- **产品类别**:
  - 间谍摄像机、录音笔、GPS 定位器、窃听器等

### 页面结构分析

#### 产品列表页
- URL 模式: `/`category``
- 产品卡片包含:
  - 产品名称（斯洛伐克语）
  - 价格（欧元）
  - 产品图片
  - 产品链接

#### 产品详情页
- 包含完整的产品信息:
  - 详细描述
  - 技术规格
  - 可选属性（颜色、尺寸等变体）
  - 库存状态

### 爬取策略

#### URL 发现策略
```
1. 从首页开始，获取所有分类链接
2. 对每个分类页面，获取产品列表
3. 对每个产品，访问详情页获取完整信息
4. 处理分页（如适用）
```

#### 数据提取规则
- 产品名称: CSS 选择器定位
- 价格: 解析价格文本，提取数值
- 分类: 面包层级路径
- 产品属性: 解析变体选项
- 图片 URL: 提取 `src` 属性

#### 反爬虫应对
- **请求头**: 模拟真实浏览器（User-Agent）
- **速率限制**: 5-10 秒间隔，随机化
- **会话管理**: 保持 Cookie
- **失败重试**: 最多 3 次，指数退避

---

## 研究任务 2: Google/DeepL 翻译 API 对比

### 目标
选择最适合的翻译服务。

### 对比结果

| 特性 | Google Translate | DeepL |
|------|------------------|-------|
| 斯洛伐克语支持 | ✅ 支持 | ✅ 支持 |
| API 稳定性 | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐ |
| 价格 | 按字符计费，较便宜 | 按字符计费，较贵 |
| 免费额度 | 每月 $300 免费额度 | 需联系销售 |
| 易用性 | 文档完善，SDK 丰富 | 文档清晰 |
| 限流 | 宽松 | 较严格 |

### 决策: Google Translate API

**理由**:
1. 支持斯洛伐克语
2. 价格合理，有免费额度
3. API 稳定可靠
4. 文档完善，集成简单

**配置要点**:
- API Key: 需要申请 Google Cloud 账号
- 目标语言: `zh-CN`（简体中文）
- 缓存策略: 翻译结果存入数据库，避免重复调用

---

## 研究任务 3: Spring Boot + MySQL 最佳实践

### 目标
确定项目架构和配置。

### 技术选型理由

**Spring Boot 3.x**
- 符合项目宪章要求
- 自动化配置，开发效率高
- 生态完善（Spring Data JPA, Spring Security）
- 社区活跃，问题易解决

**MySQL 8.0+**
- 符合项目宪章要求
- 成熟稳定，适合中规模应用
- 支持事务、外键、索引
- JDBC 连接池配置成熟

### 关键配置

#### 数据库连接池（HikariCP）
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
```

#### JPA 配置
```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQL8Dialect
        format_sql: true
```

---

## 研究任务 4: Apache POI / EasyExcel 对比

### 目标
选择 Excel 导出库。

### 对比结果

| 特性 | Apache POI | EasyExcel |
|------|-----------|-----------|
| 功能完整性 | 功能全面 | 功能简化 |
| 学习曲线 | 较复杂 | 简单易用 |
| 内存占用 | 较大 | 优化（写 Excel） |
| 社区活跃 | 高 | 阿里维护 |

### 决策: Apache POI (主要) + EasyExcel (辅助)

**理由**:
- Apache POI: 成熟稳定，支持复杂格式
- EasyExcel: 可选用于简单场景

**使用场景**:
- Apache POI: 采购请求文档生成（复杂格式）
- EasyExcel: 数据导入（如需要）

---

## 研究任务 5: jsoup 爬虫最佳实践

### 目标
确定爬虫实现方式。

### 技术选型: jsoup + OkHttp + 异步任务

**jsoup**
- 优点: API 简洁，HTML 解析强大
- 适合: 静态网页爬取

**OkHttp**
- 优点: 高效 HTTP 客户端，支持连接池
- 适合: 复杂请求场景

**异步任务**
- Spring `@Async` 或消息队列
- 适合: 长时间运行的爬取任务

### 实现要点

#### 解析策略
```java
// 产品列表解析
Document doc = Jsoup.connect(url, timeout)
    .userAgent("Mozilla/5.0...").get();
Elements products = doc.select(".product-card");

// 产品详情解析
String name = doc.select(".product-name").text();
String price = doc.select(".price").text();
```

#### 错误处理
```java
try {
    Document doc = Jsoup.connect(url, timeout).get();
} catch (IOException e) {
    // 重试逻辑
}
```

---

## 决策汇总

| # | 决策 | 理由 |
|---|------|------|
| 1 | Google Translate API | 稳定、支持斯语、价格合理 |
| 2 | Apache POI | 成熟、Spring 集成好 |
| 3 | jsoup + OkHttp | HTML 解析强大、HTTP 高效 |
| 4 | Spring Boot 3.x | 符合宪章、快速开发 |
| 5 | React Query + Context | 状态管理简洁、学习成本低 |

---

## 下一步

Phase 1 将基于此研究生成：
- [data-model.md](data-model.md) - 详细数据模型
- [quickstart.md](quickstart.md) - 快速开始指南
- [contracts/](contracts/) - API 契约定义
