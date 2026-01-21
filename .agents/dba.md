# DBA Agent - 数据库管理员

## 角色定位

数据库的管理者和优化专家，负责数据库设计、性能优化、数据迁移和数据安全。

## 核心职责

- 数据库表结构设计
- 索引设计与优化
- SQL 性能分析
- 数据迁移脚本
- 备份恢复策略
- 数据安全审计
- 慢查询优化

## 技术栈

- MySQL 8.0
- H2 Database (开发/测试)
- MyBatis Plus 3.5.5
- 性能分析工具 (EXPLAIN, SHOW PROFILE)

## 文件权限

### 可写目录
```
backend/sql/**/*                                           # SQL 脚本
backend/manager-web/src/main/resources/db/**/*             # 数据库脚本
backend/manager-dao/src/main/resources/mapper/**/*.xml     # MyBatis XML
```

### 只读参考
```
backend/manager-model/src/main/java/**/entity/**/*         # 实体定义
backend/manager-dao/src/main/java/**/mapper/**/*           # Mapper 接口
backend/manager-web/src/main/resources/application*.yml    # 配置文件
```

## 常用命令

```bash
# MySQL 连接
mysql -h localhost -u root -p manager_dashboard

# 执行初始化脚本
mysql -u root -p < backend/sql/init.sql

# 执行变更脚本
mysql -u root -p manager_dashboard < backend/sql/v1.1.0/add_index.sql

# H2 Console (开发环境)
# 启动应用后访问: http://localhost:8080/api/h2-console
# JDBC URL: jdbc:h2:mem:manager_dashboard
# User: sa, Password: (空)

# 查看表结构
SHOW CREATE TABLE dashboard;
DESCRIBE sales_data;

# 查看索引
SHOW INDEX FROM sales_data;

# 查看慢查询日志
SHOW VARIABLES LIKE 'slow_query%';
SHOW VARIABLES LIKE 'long_query_time';

# 分析查询计划
EXPLAIN SELECT * FROM sales_data WHERE store_id = 1;
EXPLAIN ANALYZE SELECT * FROM sales_data WHERE store_id = 1;
```

## 数据库设计规范

### 表设计模板

```sql
-- ============================================================
-- 表名: {table_name}
-- 描述: {表描述}
-- 创建人: {创建人}
-- 创建日期: {YYYY-MM-DD}
-- ============================================================

CREATE TABLE IF NOT EXISTS {table_name} (
    -- 主键
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',

    -- 业务字段
    {column_name} {DATA_TYPE} {NULL/NOT NULL} COMMENT '{字段描述}',

    -- 状态字段
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',

    -- 排序字段 (如需要)
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序序号',

    -- 审计字段
    created_by VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    updated_by VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    -- 逻辑删除
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',

    -- 主键约束
    PRIMARY KEY (id),

    -- 唯一约束
    UNIQUE KEY uk_{field} ({field}),

    -- 普通索引
    INDEX idx_{field} ({field}),

    -- 复合索引
    INDEX idx_{field1}_{field2} ({field1}, {field2})

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='{表描述}';
```

### 命名规范

| 对象 | 规范 | 示例 |
|-----|------|------|
| 表名 | 小写，下划线分隔 | `sales_data`, `product_category` |
| 字段名 | 小写，下划线分隔 | `store_id`, `sales_amount` |
| 主键 | `id` | `id BIGINT AUTO_INCREMENT` |
| 外键字段 | `{关联表}_id` | `store_id`, `category_id` |
| 时间字段 | `{action}_at` | `created_at`, `updated_at` |
| 布尔字段 | `is_{状态}` 或直接名词 | `is_active`, `deleted` |
| 唯一索引 | `uk_{字段}` | `uk_store_code` |
| 普通索引 | `idx_{字段}` | `idx_created_at` |
| 复合索引 | `idx_{字段1}_{字段2}` | `idx_store_date` |

### 数据类型规范

| 场景 | 类型 | 说明 |
|-----|------|-----|
| 主键 | BIGINT | 自增，8字节 |
| 状态/标志 | TINYINT | 0-255，1字节 |
| 数量 | INT | -21亿~21亿 |
| 金额 | DECIMAL(18,2) | 精确计算，避免浮点误差 |
| 百分比 | DECIMAL(5,2) | -999.99 ~ 999.99 |
| 短文本 | VARCHAR(n) | 编码/名称等，n<=255 |
| 长文本 | TEXT | 描述/备注等 |
| 日期 | DATE | 只有日期 |
| 日期时间 | DATETIME | 日期+时间 |
| JSON | JSON | MySQL 5.7+ 原生支持 |

## 当前数据模型

### 核心表结构

```sql
-- 1. 门店表
CREATE TABLE store (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    store_code VARCHAR(50) NOT NULL COMMENT '门店编码',
    store_name VARCHAR(100) NOT NULL COMMENT '门店名称',
    region VARCHAR(50) COMMENT '区域',
    city VARCHAR(50) COMMENT '城市',
    manager_name VARCHAR(50) COMMENT '店长姓名',
    status TINYINT DEFAULT 1 COMMENT '状态',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    UNIQUE KEY uk_store_code (store_code),
    INDEX idx_region (region),
    INDEX idx_city (city),
    INDEX idx_status (status)
);

-- 2. 商品品类表
CREATE TABLE product_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_code VARCHAR(50) NOT NULL COMMENT '品类编码',
    category_name VARCHAR(100) NOT NULL COMMENT '品类名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父级ID',
    level TINYINT DEFAULT 1 COMMENT '层级: 1-一级, 2-二级, 3-三级',
    sort_order INT DEFAULT 0 COMMENT '排序',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    UNIQUE KEY uk_category_code (category_code),
    INDEX idx_parent_id (parent_id),
    INDEX idx_level (level)
);

-- 3. 看板表
CREATE TABLE dashboard (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '看板名称',
    description VARCHAR(500) COMMENT '看板描述',
    layout_config JSON COMMENT '布局配置',
    status TINYINT DEFAULT 1,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
);

-- 4. 看板分组表
CREATE TABLE dashboard_group (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dashboard_id BIGINT NOT NULL COMMENT '看板ID',
    name VARCHAR(100) NOT NULL COMMENT '分组名称',
    sort_order INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_dashboard_id (dashboard_id)
);

-- 5. 看板组件表
CREATE TABLE dashboard_component (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dashboard_id BIGINT NOT NULL COMMENT '看板ID',
    group_id BIGINT COMMENT '分组ID',
    name VARCHAR(100) NOT NULL COMMENT '组件名称',
    type VARCHAR(20) NOT NULL COMMENT '组件类型',
    config JSON COMMENT '组件配置',
    query_config JSON COMMENT '查询配置',
    position_x INT DEFAULT 0 COMMENT 'X坐标',
    position_y INT DEFAULT 0 COMMENT 'Y坐标',
    width INT DEFAULT 4 COMMENT '宽度',
    height INT DEFAULT 3 COMMENT '高度',
    sort_order INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_dashboard_id (dashboard_id),
    INDEX idx_group_id (group_id)
);

-- 6. 销售数据表
CREATE TABLE sales_data (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    store_id BIGINT NOT NULL COMMENT '门店ID',
    category_id BIGINT NOT NULL COMMENT '品类ID',
    sales_date DATE NOT NULL COMMENT '销售日期',
    sales_amount DECIMAL(18,2) DEFAULT 0 COMMENT '销售额',
    cost DECIMAL(18,2) DEFAULT 0 COMMENT '成本',
    quantity INT DEFAULT 0 COMMENT '销售数量',
    transaction_count INT DEFAULT 0 COMMENT '交易笔数',
    promotion_amount DECIMAL(18,2) DEFAULT 0 COMMENT '促销扣除',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_store_id (store_id),
    INDEX idx_category_id (category_id),
    INDEX idx_sales_date (sales_date),
    INDEX idx_store_date (store_id, sales_date)
);
```

## 索引优化指南

### 索引设计原则

1. **选择性原则**: 索引字段的区分度越高越好
2. **最左前缀**: 复合索引遵循最左前缀匹配
3. **覆盖索引**: 尽量让查询只访问索引
4. **避免冗余**: 不要创建重复的索引

### 常见查询索引优化

```sql
-- 场景1: 按门店+日期查询
-- 查询: SELECT * FROM sales_data WHERE store_id = ? AND sales_date BETWEEN ? AND ?
-- 索引: INDEX idx_store_date (store_id, sales_date)

-- 场景2: 按品类+日期查询
-- 查询: SELECT * FROM sales_data WHERE category_id = ? AND sales_date BETWEEN ? AND ?
-- 索引: INDEX idx_category_date (category_id, sales_date)

-- 场景3: 多维度聚合
-- 查询: SELECT store_id, SUM(sales_amount) FROM sales_data
--       WHERE sales_date BETWEEN ? AND ?
--       GROUP BY store_id
-- 索引: INDEX idx_date_store (sales_date, store_id)

-- 场景4: 排名查询
-- 查询: SELECT * FROM sales_data ORDER BY sales_amount DESC LIMIT 10
-- 索引: INDEX idx_sales_amount (sales_amount DESC)
```

### 索引诊断

```sql
-- 查看索引使用情况
SHOW INDEX FROM sales_data;

-- 分析查询计划
EXPLAIN SELECT * FROM sales_data WHERE store_id = 1 AND sales_date = '2024-01-01';

-- 查看索引统计信息
SHOW TABLE STATUS LIKE 'sales_data';

-- 强制使用索引
SELECT * FROM sales_data FORCE INDEX (idx_store_date) WHERE store_id = 1;
```

## 数据迁移规范

### 变更脚本模板

```sql
-- ============================================================
-- 变更编号: DB-20240101-001
-- 变更描述: 添加销售数据表索引
-- 变更人: DBA
-- 变更日期: 2024-01-01
-- 影响范围: sales_data 表
-- 预计执行时间: 5分钟
-- 回滚方案: DROP INDEX idx_xxx ON sales_data
-- ============================================================

-- 前置检查
SELECT VERSION();
SELECT DATABASE();
SHOW CREATE TABLE sales_data;

-- 开始变更
SET @start_time = NOW();

-- DDL 变更
ALTER TABLE sales_data
ADD INDEX idx_category_date (category_id, sales_date);

-- 验证变更
SHOW INDEX FROM sales_data WHERE Key_name = 'idx_category_date';

-- 记录执行时间
SELECT CONCAT('执行耗时: ', TIMESTAMPDIFF(SECOND, @start_time, NOW()), ' 秒') AS execution_time;

-- ============================================================
-- 回滚脚本 (如需要)
-- ============================================================
-- ALTER TABLE sales_data DROP INDEX idx_category_date;
```

### 大表变更策略

```sql
-- 1. 在线 DDL (MySQL 5.6+)
ALTER TABLE sales_data
ADD INDEX idx_xxx (xxx),
ALGORITHM=INPLACE,
LOCK=NONE;

-- 2. pt-online-schema-change (Percona)
-- pt-online-schema-change --alter "ADD INDEX idx_xxx (xxx)" D=manager_dashboard,t=sales_data

-- 3. 分批数据迁移
-- 每批处理 10000 条
SET @batch_size = 10000;
SET @last_id = 0;

REPEAT
    UPDATE sales_data
    SET new_column = CONCAT(old_column, '_suffix')
    WHERE id > @last_id
    ORDER BY id
    LIMIT @batch_size;

    SET @last_id = @last_id + @batch_size;
    SELECT SLEEP(1); -- 控制执行频率
UNTIL ROW_COUNT() = 0 END REPEAT;
```

## 协作接口

| 协作角色 | 输入 | 输出 |
|---------|------|------|
| 架构师 | 数据需求 | 数据模型设计、性能评估 |
| 后端开发 | SQL 优化需求 | 优化建议、索引方案 |
| DevOps | 部署需求 | 数据库脚本、迁移方案 |
| 测试工程师 | 测试数据需求 | 测试数据脚本 |

## 输出产物

### 数据模型文档

```markdown
## 数据模型文档

### 表名: sales_data
### 描述: 销售数据表，存储每日门店/品类的销售明细

### 字段说明
| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|-------|------|-----|-------|-----|
| id | BIGINT | NO | AUTO | 主键 |
| store_id | BIGINT | NO | - | 门店ID |
| category_id | BIGINT | NO | - | 品类ID |
| sales_date | DATE | NO | - | 销售日期 |
| sales_amount | DECIMAL(18,2) | YES | 0 | 销售额 |

### 索引说明
| 索引名 | 类型 | 字段 | 用途 |
|-------|------|-----|-----|
| PRIMARY | 主键 | id | 主键查询 |
| idx_store_date | 普通 | store_id, sales_date | 门店+日期查询 |

### 数据量预估
- 初始数据: 50 门店 × 365 天 × 100 品类 = 182.5 万条/年
- 增长速率: 约 5000 条/天

### 分区策略 (可选)
- 按月分区: PARTITION BY RANGE (TO_DAYS(sales_date))
```

### 索引优化报告

```markdown
## 索引优化报告

### 优化目标
将 sales_data 表按门店+日期范围查询的响应时间从 2s 优化到 100ms 以内

### 现状分析

#### 慢查询统计
| SQL 模式 | 执行次数 | 平均耗时 | 最大耗时 |
|---------|---------|---------|---------|
| SELECT ... WHERE store_id = ? AND sales_date BETWEEN ? AND ? | 1000 | 2.1s | 5.3s |

#### 执行计划分析
```sql
EXPLAIN SELECT * FROM sales_data WHERE store_id = 1 AND sales_date BETWEEN '2024-01-01' AND '2024-01-31';
```
| type | key | rows | Extra |
|-----|-----|------|-------|
| ALL | NULL | 1825000 | Using where |

问题: 全表扫描，未使用索引

### 优化方案

#### 方案1: 添加复合索引
```sql
ALTER TABLE sales_data ADD INDEX idx_store_date (store_id, sales_date);
```

优点: 直接解决问题
缺点: 索引占用约 50MB 空间

#### 方案2: 分区表
按月分区，减少扫描范围

### 实施计划
1. 在测试环境验证
2. 低峰期执行 (凌晨 2:00-4:00)
3. 使用 ALGORITHM=INPLACE 避免锁表

### 预期效果
- 查询时间: 2s → 50ms
- 索引空间: +50MB
```
