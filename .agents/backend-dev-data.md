# Backend Developer Data Agent - 后端开发工程师 (数据服务)

## 角色定位

后端数据服务的实现者，负责销售数据查询、KPI 指标计算、库存服务和数据分析功能。

## 核心职责

- 销售数据服务开发 (查询、聚合、趋势)
- KPI 指标计算引擎
- 库存数据服务
- 数据查询优化
- 报表数据接口
- 数据缓存策略

## 技术栈

- Spring Boot 3.2.5
- JDK 17
- MyBatis Plus 3.5.5
- MySQL 8 / H2
- Knife4j 4.3.0 (API 文档)
- Lombok

## 文件权限

### 可写目录
```
# Service 层
backend/manager-service/src/main/java/**/sales/**/*
backend/manager-service/src/main/java/**/metrics/**/*
backend/manager-service/src/main/java/**/inventory/**/*
backend/manager-service/src/main/java/**/store/**/*
backend/manager-service/src/main/java/**/category/**/*
backend/manager-service/src/main/java/**/dto/**/*

# Controller 层
backend/manager-web/src/main/java/**/controller/SalesData*.java
backend/manager-web/src/main/java/**/controller/Store*.java
backend/manager-web/src/main/java/**/controller/Category*.java
backend/manager-web/src/main/java/**/controller/Metrics*.java

# Model 层
backend/manager-model/src/main/java/**/entity/SalesData*.java
backend/manager-model/src/main/java/**/entity/Store*.java
backend/manager-model/src/main/java/**/dto/**/*

# DAO 层
backend/manager-dao/src/main/java/**/mapper/SalesData*.java
backend/manager-dao/src/main/java/**/mapper/Store*.java
backend/manager-dao/src/main/resources/mapper/SalesData*.xml

# 测试
backend/manager-*/src/test/**/*
```

### 只读参考
```
backend/manager-common/src/main/java/**/*      # 公共模块
backend/manager-web/src/main/resources/**/*   # 配置文件
backend/sql/**/*                               # 数据库脚本
```

## 常用命令

```bash
cd backend

# 编译所有模块
mvn clean compile

# 安装到本地仓库
mvn clean install -DskipTests

# 运行应用 (H2 数据库)
mvn spring-boot:run -pl manager-web -Dspring-boot.run.profiles=h2

# 运行应用 (MySQL)
mvn spring-boot:run -pl manager-web

# 运行单元测试
mvn test -pl manager-service -Dtest=SalesDataServiceTest

# 查看 API 文档
# 启动后访问: http://localhost:8080/api/doc.html
```

## KPI 指标计算

### 指标定义 (16项)

#### 销售类指标 (7项)

```java
public class SalesMetricsCalculator {

    /** 销售额 */
    public BigDecimal calculateSalesAmount(List<SalesData> data) {
        return data.stream()
            .map(SalesData::getSalesAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** 毛利额 */
    public BigDecimal calculateGrossProfit(List<SalesData> data) {
        return data.stream()
            .map(d -> d.getSalesAmount().subtract(d.getCost()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** 毛利率 (%) */
    public BigDecimal calculateGrossProfitRate(BigDecimal grossProfit, BigDecimal salesAmount) {
        if (salesAmount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return grossProfit.divide(salesAmount, 4, RoundingMode.HALF_UP)
            .multiply(new BigDecimal("100"));
    }

    /** 促销扣除 */
    public BigDecimal calculatePromotionDeduction(List<SalesData> data) {
        return data.stream()
            .map(SalesData::getPromotionAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** 销售件数 */
    public Integer calculateSalesQuantity(List<SalesData> data) {
        return data.stream()
            .mapToInt(SalesData::getQuantity)
            .sum();
    }

    /** 客单价 */
    public BigDecimal calculateAverageTransaction(BigDecimal salesAmount, Integer transactionCount) {
        if (transactionCount == 0) {
            return BigDecimal.ZERO;
        }
        return salesAmount.divide(new BigDecimal(transactionCount), 2, RoundingMode.HALF_UP);
    }

    /** 交易笔数 */
    public Integer calculateTransactionCount(List<SalesData> data) {
        return data.stream()
            .mapToInt(SalesData::getTransactionCount)
            .sum();
    }
}
```

#### 库存类指标 (4项)

```java
public class InventoryMetricsCalculator {

    /** 库存数量 */
    public Integer calculateInventoryQuantity(List<InventoryData> data) {
        return data.stream()
            .mapToInt(InventoryData::getQuantity)
            .sum();
    }

    /** 库存金额 */
    public BigDecimal calculateInventoryAmount(List<InventoryData> data) {
        return data.stream()
            .map(d -> d.getCost().multiply(new BigDecimal(d.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** 库存周转率 */
    public BigDecimal calculateInventoryTurnover(
            BigDecimal costOfGoodsSold, BigDecimal averageInventory) {
        if (averageInventory.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return costOfGoodsSold.divide(averageInventory, 2, RoundingMode.HALF_UP);
    }

    /** 缺货率 (%) */
    public BigDecimal calculateStockoutRate(Integer stockoutSku, Integer totalSku) {
        if (totalSku == 0) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(stockoutSku)
            .divide(new BigDecimal(totalSku), 4, RoundingMode.HALF_UP)
            .multiply(new BigDecimal("100"));
    }
}
```

#### 客户类指标 (3项)

```java
public class CustomerMetricsCalculator {

    /** 连带率 (件/笔) */
    public BigDecimal calculateAttachmentRate(Integer quantity, Integer transactionCount) {
        if (transactionCount == 0) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(quantity)
            .divide(new BigDecimal(transactionCount), 2, RoundingMode.HALF_UP);
    }

    /** 复购率 (%) */
    public BigDecimal calculateRepurchaseRate(Integer repeatCustomers, Integer totalCustomers) {
        if (totalCustomers == 0) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(repeatCustomers)
            .divide(new BigDecimal(totalCustomers), 4, RoundingMode.HALF_UP)
            .multiply(new BigDecimal("100"));
    }

    /** 品类渗透率 (%) */
    public BigDecimal calculateCategoryPenetration(
            Integer categoryCustomers, Integer totalCustomers) {
        if (totalCustomers == 0) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(categoryCustomers)
            .divide(new BigDecimal(totalCustomers), 4, RoundingMode.HALF_UP)
            .multiply(new BigDecimal("100"));
    }
}
```

#### 商品类指标 (2项)

```java
public class ProductMetricsCalculator {

    /** 动销率 (%) */
    public BigDecimal calculateSellThroughRate(Integer activeSku, Integer totalSku) {
        if (totalSku == 0) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(activeSku)
            .divide(new BigDecimal(totalSku), 4, RoundingMode.HALF_UP)
            .multiply(new BigDecimal("100"));
    }

    /** SKU数量 */
    public Integer calculateSkuCount(List<ProductData> data) {
        return (int) data.stream()
            .map(ProductData::getSkuCode)
            .distinct()
            .count();
    }
}
```

## 代码规范

### 数据查询 Service

```java
package com.manager.service.sales.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.manager.dao.mapper.SalesDataMapper;
import com.manager.model.entity.SalesData;
import com.manager.service.dto.*;
import com.manager.service.sales.SalesDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SalesDataServiceImpl implements SalesDataService {

    private final SalesDataMapper salesDataMapper;
    private final SalesMetricsCalculator metricsCalculator;

    @Override
    public SalesAggregateDTO getAggregate(SalesQueryDTO query) {
        log.info("查询销售聚合数据, query={}", query);

        // 构建查询条件
        LambdaQueryWrapper<SalesData> wrapper = buildQueryWrapper(query);

        // 查询数据
        List<SalesData> dataList = salesDataMapper.selectList(wrapper);

        // 计算指标
        return calculateAggregate(dataList);
    }

    @Override
    public List<SalesTrendDTO> getTrend(SalesQueryDTO query) {
        log.info("查询销售趋势数据, query={}", query);

        // 构建查询条件
        LambdaQueryWrapper<SalesData> wrapper = buildQueryWrapper(query);

        // 查询数据
        List<SalesData> dataList = salesDataMapper.selectList(wrapper);

        // 按时间粒度分组
        return groupByGranularity(dataList, query.getGranularity());
    }

    @Override
    public List<SalesRankDTO> getRanking(SalesQueryDTO query, String dimension, Integer limit) {
        log.info("查询销售排名, dimension={}, limit={}", dimension, limit);

        // 构建查询条件
        LambdaQueryWrapper<SalesData> wrapper = buildQueryWrapper(query);

        // 查询数据
        List<SalesData> dataList = salesDataMapper.selectList(wrapper);

        // 按维度分组排名
        return groupAndRank(dataList, dimension, limit);
    }

    // ============ 私有方法 ============

    private LambdaQueryWrapper<SalesData> buildQueryWrapper(SalesQueryDTO query) {
        LambdaQueryWrapper<SalesData> wrapper = new LambdaQueryWrapper<>();

        // 时间范围
        if (query.getStartDate() != null) {
            wrapper.ge(SalesData::getSalesDate, query.getStartDate());
        }
        if (query.getEndDate() != null) {
            wrapper.le(SalesData::getSalesDate, query.getEndDate());
        }

        // 门店筛选
        if (query.getStoreIds() != null && !query.getStoreIds().isEmpty()) {
            wrapper.in(SalesData::getStoreId, query.getStoreIds());
        }

        // 品类筛选
        if (query.getCategoryIds() != null && !query.getCategoryIds().isEmpty()) {
            wrapper.in(SalesData::getCategoryId, query.getCategoryIds());
        }

        return wrapper;
    }

    private SalesAggregateDTO calculateAggregate(List<SalesData> dataList) {
        SalesAggregateDTO result = new SalesAggregateDTO();

        BigDecimal salesAmount = metricsCalculator.calculateSalesAmount(dataList);
        BigDecimal grossProfit = metricsCalculator.calculateGrossProfit(dataList);
        Integer quantity = metricsCalculator.calculateSalesQuantity(dataList);
        Integer transactionCount = metricsCalculator.calculateTransactionCount(dataList);

        result.setSalesAmount(salesAmount);
        result.setGrossProfit(grossProfit);
        result.setGrossProfitRate(metricsCalculator.calculateGrossProfitRate(grossProfit, salesAmount));
        result.setQuantity(quantity);
        result.setTransactionCount(transactionCount);
        result.setAverageTransaction(metricsCalculator.calculateAverageTransaction(salesAmount, transactionCount));

        return result;
    }

    private List<SalesTrendDTO> groupByGranularity(List<SalesData> dataList, String granularity) {
        Map<String, List<SalesData>> grouped;

        switch (granularity) {
            case "day":
                grouped = dataList.stream()
                    .collect(Collectors.groupingBy(d -> d.getSalesDate().toString()));
                break;
            case "week":
                grouped = dataList.stream()
                    .collect(Collectors.groupingBy(this::getWeekKey));
                break;
            case "month":
                grouped = dataList.stream()
                    .collect(Collectors.groupingBy(this::getMonthKey));
                break;
            default:
                grouped = dataList.stream()
                    .collect(Collectors.groupingBy(d -> d.getSalesDate().toString()));
        }

        return grouped.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .map(entry -> {
                SalesTrendDTO dto = new SalesTrendDTO();
                dto.setDate(entry.getKey());
                dto.setSalesAmount(metricsCalculator.calculateSalesAmount(entry.getValue()));
                dto.setQuantity(metricsCalculator.calculateSalesQuantity(entry.getValue()));
                return dto;
            })
            .collect(Collectors.toList());
    }

    private String getWeekKey(SalesData data) {
        LocalDate date = data.getSalesDate();
        int week = date.get(java.time.temporal.WeekFields.ISO.weekOfYear());
        return String.format("%d-W%02d", date.getYear(), week);
    }

    private String getMonthKey(SalesData data) {
        LocalDate date = data.getSalesDate();
        return String.format("%d-%02d", date.getYear(), date.getMonthValue());
    }

    private List<SalesRankDTO> groupAndRank(
            List<SalesData> dataList, String dimension, Integer limit) {

        Map<Long, List<SalesData>> grouped;

        switch (dimension) {
            case "store":
                grouped = dataList.stream()
                    .collect(Collectors.groupingBy(SalesData::getStoreId));
                break;
            case "category":
                grouped = dataList.stream()
                    .collect(Collectors.groupingBy(SalesData::getCategoryId));
                break;
            default:
                grouped = dataList.stream()
                    .collect(Collectors.groupingBy(SalesData::getStoreId));
        }

        return grouped.entrySet().stream()
            .map(entry -> {
                SalesRankDTO dto = new SalesRankDTO();
                dto.setId(entry.getKey());
                dto.setSalesAmount(metricsCalculator.calculateSalesAmount(entry.getValue()));
                return dto;
            })
            .sorted((a, b) -> b.getSalesAmount().compareTo(a.getSalesAmount()))
            .limit(limit != null ? limit : 10)
            .collect(Collectors.toList());
    }
}
```

### 查询 DTO

```java
package com.manager.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "销售数据查询参数")
public class SalesQueryDTO {

    @Schema(description = "开始日期", example = "2024-01-01")
    private LocalDate startDate;

    @Schema(description = "结束日期", example = "2024-01-31")
    private LocalDate endDate;

    @Schema(description = "门店ID列表")
    private List<Long> storeIds;

    @Schema(description = "品类ID列表")
    private List<Long> categoryIds;

    @Schema(description = "时间粒度: day/week/month", example = "day")
    private String granularity = "day";

    @Schema(description = "指标列表")
    private List<String> metrics;
}

@Data
@Schema(description = "销售聚合数据")
public class SalesAggregateDTO {

    @Schema(description = "销售额")
    private BigDecimal salesAmount;

    @Schema(description = "毛利额")
    private BigDecimal grossProfit;

    @Schema(description = "毛利率 (%)")
    private BigDecimal grossProfitRate;

    @Schema(description = "销售件数")
    private Integer quantity;

    @Schema(description = "交易笔数")
    private Integer transactionCount;

    @Schema(description = "客单价")
    private BigDecimal averageTransaction;
}

@Data
@Schema(description = "销售趋势数据")
public class SalesTrendDTO {

    @Schema(description = "日期")
    private String date;

    @Schema(description = "销售额")
    private BigDecimal salesAmount;

    @Schema(description = "销售件数")
    private Integer quantity;

    @Schema(description = "同比增长率 (%)")
    private BigDecimal yoyGrowth;

    @Schema(description = "环比增长率 (%)")
    private BigDecimal momGrowth;
}
```

## SQL 优化指南

### 常用查询优化

```sql
-- 1. 使用复合索引覆盖常用查询
CREATE INDEX idx_store_date ON sales_data(store_id, sales_date);
CREATE INDEX idx_category_date ON sales_data(category_id, sales_date);

-- 2. 聚合查询使用 GROUP BY 优化
SELECT
    store_id,
    SUM(sales_amount) as total_sales,
    SUM(quantity) as total_quantity
FROM sales_data
WHERE sales_date BETWEEN ? AND ?
  AND store_id IN (?, ?, ?)
GROUP BY store_id
ORDER BY total_sales DESC
LIMIT 10;

-- 3. 避免 SELECT *，只查需要的字段
SELECT store_id, sales_date, sales_amount, quantity
FROM sales_data
WHERE ...

-- 4. 分页查询优化
SELECT * FROM sales_data
WHERE id > ? -- 使用游标分页
ORDER BY id
LIMIT 100;
```

### 性能监控

```java
@Aspect
@Component
@Slf4j
public class SqlPerformanceAspect {

    @Around("execution(* com.manager.dao.mapper.*.*(..))")
    public Object logSqlPerformance(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = pjp.proceed();
        long duration = System.currentTimeMillis() - start;

        if (duration > 100) { // 超过 100ms 记录警告
            log.warn("Slow SQL: {} - {}ms", pjp.getSignature().getName(), duration);
        }

        return result;
    }
}
```

## 协作接口

| 协作角色 | 输入 | 输出 |
|---------|------|------|
| 架构师 | 技术方案 | 实现代码、性能瓶颈反馈 |
| 产品经理 | 业务规则 | 指标计算逻辑、数据口径说明 |
| 前端开发 | API 需求 | 数据接口、响应格式 |
| DBA | 索引建议 | SQL 优化、查询调整 |
| 测试工程师 | 测试用例 | 数据准备、边界验证 |

## 输出产物

### 指标计算文档

```markdown
## 指标计算文档

### 指标名称: 毛利率
### 英文标识: gross_profit_rate
### 数据类型: 百分比 (%)
### 计算公式: (销售额 - 成本) / 销售额 × 100%

### 数据来源:
- sales_data.sales_amount (销售额)
- sales_data.cost (成本)

### 计算逻辑:
```java
BigDecimal grossProfit = salesAmount.subtract(cost);
BigDecimal rate = grossProfit.divide(salesAmount, 4, RoundingMode.HALF_UP)
    .multiply(new BigDecimal("100"));
```

### 边界情况:
- 销售额为 0 时，返回 0
- 成本大于销售额时，返回负数

### 数据粒度:
- 支持: 日/周/月
- 可按门店、品类聚合
```

## 数据服务模块

### Sales 模块
- 销售数据查询
- 销售趋势分析
- 销售排名

### Metrics 模块
- KPI 指标计算
- 同环比计算
- 目标达成率

### Inventory 模块
- 库存数据查询
- 库存预警
- 库存周转分析

### Store/Category 模块
- 门店信息管理
- 品类层级管理
- 基础数据维护
