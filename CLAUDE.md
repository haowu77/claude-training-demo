# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Manager Dashboard (经理人看板) is a full-stack retail management dashboard with real-time sales analytics and data visualization. The project consists of a Vue 3 frontend and Spring Boot backend.

## Commands

### Frontend (Vue 3 + Vite)

```bash
cd frontend
npm install
npm run dev      # Dev server at localhost:3000 (proxies /api to backend)
npm run build    # Type-check and build for production
npm run preview  # Preview production build
```

### Backend (Spring Boot + Maven)

```bash
cd backend
mvn clean install                    # Build all modules
mvn spring-boot:run -pl manager-web  # Run the application (port 8080)
```

### Database Setup

```bash
mysql -u root -p < backend/sql/init.sql  # Initialize MySQL schema
```

## Architecture

### Frontend Structure

Vue 3 with Composition API, Element Plus UI, ECharts visualization, and Pinia state management.

```
frontend/src/
├── api/          # Axios API service layer
├── components/   # Reusable Vue components
├── composables/  # Vue composables (hooks)
├── layouts/      # Layout components
├── mock/         # Mock.js data for development (enabled by default)
├── router/       # Vue Router configuration
├── stores/       # Pinia stores (dashboard.ts, app.ts)
├── types/        # TypeScript type definitions
├── utils/        # Utility functions
└── views/        # Page components (DashboardView.vue)
```

**Key Configuration:**
- `vite.config.ts`: Auto-imports Vue/Pinia APIs, auto-registers Element Plus components, enables mock server
- Path alias: `@` maps to `src/`
- Dev proxy: `/api/*` -> `http://localhost:8080`

### Backend Structure

Spring Boot 3.2.5 with layered architecture, MyBatis Plus ORM, and Knife4j API documentation.

```
backend/
├── manager-common/   # Utilities, Result wrapper, DateRangeUtil
├── manager-model/    # Entity classes
├── manager-dao/      # MyBatis mappers and XML
├── manager-service/  # Business logic layer
│   ├── aggregation/  # Data aggregation
│   ├── dashboard/    # Dashboard service
│   ├── dto/          # Data transfer objects (24+ DTOs)
│   ├── metrics/      # KPI calculations
│   ├── mock/         # Mock data generation
│   └── sales/        # Sales data service
└── manager-web/      # REST controllers and config
    └── controller/   # SalesDataController, StoreController, CategoryController
```

**Key Endpoints (context-path: /api):**
- `GET /sales/summary` - Sales summary with date range
- `GET /sales/trend` - Sales trends (DAY/WEEK/MONTH granularity)
- `GET /sales/rank/store` - Store rankings
- `GET /sales/metrics` - 16 core KPIs
- `GET /sales/today|this-week|this-month` - Period summaries

**API Documentation:** http://localhost:8080/api/doc.html (Knife4j)

### Data Flow

1. Frontend components call API services in `src/api/`
2. Vite dev server proxies `/api/*` requests to Spring Boot
3. Controllers delegate to service layer
4. Services use MyBatis Plus mappers for data access
5. Responses wrapped in `Result<T>` for consistent format

## Database

MySQL 8.0+ with tables: `dashboard`, `dashboard_component`, `dashboard_group`, `store`, `sales_data`, `category`, `inventory`

Connection: `localhost:3306/manager_dashboard` (configure in `application.yml`)

## Development Guidelines

### API 最大化复用原则

设计和开发接口时，优先复用现有接口，避免创建功能重复的新接口：

1. **新增功能前先检查现有接口** - 查看是否可通过添加可选参数扩展现有接口
2. **使用通用查询参数** - 如 `startDate/endDate`、`storeIds`、`granularity` 等支持多场景
3. **返回结构保持一致** - 相似数据使用统一的 DTO 结构，便于前端复用
4. **避免为单一页面创建专用接口** - 优先组合调用现有接口
