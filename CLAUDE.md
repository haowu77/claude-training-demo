# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

经理人看板 (Manager Dashboard) - A retail store management data visualization platform providing real-time sales analysis, inventory monitoring, and multi-dimensional KPI displays. Built with Spring Boot 3 backend and Vue 3 frontend.

## Commands

### Backend (Spring Boot + Maven)

```bash
cd backend

# Install dependencies and build all modules
mvn clean install

# Run the application (MySQL)
mvn spring-boot:run -pl manager-web

# Run with H2 in-memory database (for testing/demo)
mvn spring-boot:run -pl manager-web -Dspring-boot.run.profiles=h2

# Run a single test class
mvn test -pl manager-service -Dtest=SalesDataServiceTest

# Run tests for a specific module
mvn test -pl manager-service
```

### Frontend (Vue 3 + Vite)

```bash
cd frontend

npm install
npm run dev          # Start dev server at localhost:3000
npm run build        # Production build
npm run lint         # ESLint
npm run type-check   # TypeScript check
```

### Database

```bash
# Initialize MySQL database
mysql -u root -p < backend/sql/init.sql

> 当前的备选方案是h2
```

### Access Points
- Frontend: http://localhost:3000
- Backend API: http://localhost:8080/api
- Swagger UI: http://localhost:8080/api/doc.html
- H2 Console (h2 profile): http://localhost:8080/api/h2-console

## Architecture

### Backend: 5-Layer Maven Multi-Module

```
backend/
├── manager-common    → Shared utilities: Result wrapper, exceptions, DateRangeUtil
├── manager-model     → Entities (BaseEntity, Dashboard, Store, SalesData) + DTOs
├── manager-dao       → MyBatis Plus Mappers
├── manager-service   → Business logic organized by domain
│   ├── dashboard/    → Dashboard CRUD, layout management
│   ├── sales/        → Sales data queries and aggregation
│   ├── metrics/      → KPI calculations (MetricsCalculator)
│   ├── store/        → Store information
│   ├── category/     → Product category hierarchy
│   └── aggregation/  → Cross-domain data aggregation
└── manager-web       → Controllers + Spring Boot config (entry point)
```

**Module Dependencies:** web → service → dao → model → common

### Frontend: Vue 3 Component Architecture

```
frontend/src/
├── api/           → Axios API clients (storeApi, dashboardApi, salesDataApi, etc.)
├── components/
│   ├── charts/    → ECharts wrappers (BarChart, LineChart, PieChart, DataTable)
│   └── filters/   → Filter components (StoreSelector, TimeRangePicker, MetricSelector)
├── composables/   → Vue composables (useDashboard, useGridLayout)
├── stores/        → Pinia stores
│   ├── app.ts     → Global data (stores, categories, base data)
│   └── dashboard.ts → Dashboard state, widgets, component config
├── types/         → TypeScript definitions
└── views/         → Page components
```

**Layout:** Three-panel design (DashboardList sidebar | ConfigPanel | DashboardCanvas grid)

**Data Flow:**
1. `DashboardView.vue` loads base data → `appStore`
2. User configures widget via `ConfigPanel.vue` (multi-step wizard)
3. Widget added to `dashboardStore.currentDashboard.widgets`
4. `DashboardCanvas.vue` renders widgets in `GridLayout`
5. Layout changes persisted via `dashboardApi.saveLayout()`

## Key Patterns

### Backend
- **Unified Response:** All APIs return `Result<T>` with `success()` / `fail()` factory methods
- **Soft Delete:** Entities use `deleted` field (0=active, 1=deleted)
- **JSON Config Storage:** Dashboard layouts stored as JSON in `layout_config` column
- **MyBatis Plus:** Auto CRUD via BaseMapper, logical delete support

### Frontend
- **State Management:** Pinia with two main stores (app for global data, dashboard for UI state)
- **Grid Layout:** grid-layout-plus for drag-and-drop dashboard widgets (12-column, 80px row height)
- **API Layer:** Axios with interceptors for auth tokens and error handling
- **Component Config:** Multi-step wizard builds ComponentConfig → Widget
- **Widget Types:** 'line' | 'bar' | 'pie' | 'table' | 'card' | 'gauge' | 'mixed'

## KPI Metrics (16 items)

Sales: 销售额, 毛利额, 毛利率, 促销扣除, 销售件数, 客单价, 交易笔数
Inventory: 库存数量, 库存金额, 库存周转率, 缺货率
Customer: 连带率, 复购率, 品类渗透率
Product: 动销率, SKU数量

## Database Tables

- `dashboard` / `dashboard_group` / `dashboard_component` - Dashboard configuration
- `store` - Store info (code, region, city, manager)
- `product_category` - 3-level category tree
- `sales_data` - Time-series sales metrics by store and category

## Key Files

**Backend:**
- `manager-web/.../application.yml` - Database and server config
- `manager-service/.../MetricsCalculator.java` - KPI calculation logic
- `manager-common/.../GlobalExceptionHandler.java` - Error handling

**Frontend:**
- `stores/dashboard.ts` - Dashboard/widget state, configuration actions
- `stores/app.ts` - Global state (stores, categories, base data)
- `components/DashboardCanvas.vue` - Grid layout with drag-drop
- `components/ConfigPanel.vue` - Multi-step widget configuration wizard
- `utils/request.ts` - Axios instance with auth interceptors

Development Guidelines

### Git Commit Guidelines

每次提交代码前，需要统计并告知本次提交修改的代码行数（包括新增和删除的行数）。

### API Reuse Principle (API 最大化复用原则)

When designing APIs, prioritize reusing existing endpoints:

1. **Check existing endpoints first** - Extend via optional parameters when possible
2. **Use generic query params** - `startDate/endDate`, `storeIds`, `granularity` support multiple use cases
3. **Consistent response structures** - Similar data uses unified DTOs for frontend reuse
4. **Avoid page-specific endpoints** - Prefer composing calls to existing endpoints

## Team Agents

团队角色的 AI Agent 配置文件，用于辅助各角色的日常工作。每个 agent 包含角色职责、技术栈、代码规范、协作接口和输出产物模板。

配置文件目录: `.agents/`

### Agent 索引

| 角色 | 文件 | 职责概述 |
|-----|------|---------|
| 架构师 | [.agents/architect.md](.agents/architect.md) | 系统架构设计、技术选型、代码规范制定 |
| 产品经理 | [.agents/product-manager.md](.agents/product-manager.md) | 需求分析、用户故事拆分、验收标准定义 |
| 测试工程师A | [.agents/qa-backend.md](.agents/qa-backend.md) | 后端单元测试、API 测试、性能测试 |
| 测试工程师B | [.agents/qa-frontend.md](.agents/qa-frontend.md) | 前端组件测试、E2E 测试、兼容性测试 |
| 前端开发 | [.agents/frontend-dev.md](.agents/frontend-dev.md) | Vue 3 组件开发、Pinia 状态管理、ECharts 图表 |
| 后端开发A | [.agents/backend-dev-core.md](.agents/backend-dev-core.md) | Dashboard/Component 核心业务服务 |
| 后端开发B | [.agents/backend-dev-data.md](.agents/backend-dev-data.md) | 销售数据服务、KPI 指标计算引擎 |
| DBA | [.agents/dba.md](.agents/dba.md) | 数据库设计、索引优化、数据迁移 |
| DevOps | [.agents/devops.md](.agents/devops.md) | CI/CD 流水线、Docker 容器化、环境管理 |

### 使用方式

1. **角色专属对话**: 在 Claude Code 中引用对应 agent 文件，获取该角色的专业指导
2. **代码规范参考**: 各 agent 包含详细的代码模板和规范示例
3. **协作接口**: 明确各角色之间的输入输出边界
4. **产物模板**: 提供标准化的文档模板 (PRD、测试用例、API 文档等)

### RACI 协作矩阵

| 活动 | 架构师 | PM | QA | 前端 | 后端 | DBA | DevOps |
|-----|--------|-----|-----|------|------|-----|--------|
| 需求分析 | C | R | I | C | C | I | I |
| 架构设计 | R | I | I | C | C | C | C |
| 数据库设计 | C | I | I | I | C | R | I |
| API 设计 | A | I | I | C | R | C | I |
| 前端开发 | I | A | I | R | C | I | I |
| 后端开发 | I | A | I | C | R | C | I |
| 测试执行 | I | A | R | C | C | I | I |
| 部署上线 | I | I | C | I | I | C | R |

R=Responsible(执行), A=Accountable(负责), C=Consulted(咨询), I=Informed(通知)