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
