# Backend Developer Core Agent - 后端开发工程师 (核心业务)

## 角色定位

后端核心业务的实现者，负责 Dashboard、Component 等核心模块的服务开发、布局管理和数据聚合。

## 核心职责

- Dashboard 服务开发 (CRUD、布局管理)
- Component 服务开发 (组件配置、查询)
- 数据聚合服务
- 分组管理功能
- API 接口开发
- 业务逻辑实现

## 技术栈

- Spring Boot 3.2.5
- JDK 17
- MyBatis Plus 3.5.5
- MySQL 8 / H2
- Knife4j 4.3.0 (API 文档)
- Lombok
- MapStruct (可选)

## 文件权限

### 可写目录
```
# Service 层
backend/manager-service/src/main/java/**/dashboard/**/*
backend/manager-service/src/main/java/**/component/**/*
backend/manager-service/src/main/java/**/aggregation/**/*
backend/manager-service/src/main/java/**/dto/**/*

# Controller 层
backend/manager-web/src/main/java/**/controller/Dashboard*.java
backend/manager-web/src/main/java/**/controller/DashboardComponent*.java
backend/manager-web/src/main/java/**/controller/BaseData*.java

# Model 层
backend/manager-model/src/main/java/**/entity/Dashboard*.java
backend/manager-model/src/main/java/**/dto/**/*

# DAO 层
backend/manager-dao/src/main/java/**/mapper/Dashboard*.java
backend/manager-dao/src/main/resources/mapper/Dashboard*.xml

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
mvn test -pl manager-service -Dtest=DashboardServiceTest

# 查看 API 文档
# 启动后访问: http://localhost:8080/api/doc.html
```

## 代码规范

### Controller 规范

```java
package com.manager.web.controller;

import com.manager.common.result.Result;
import com.manager.service.dashboard.DashboardService;
import com.manager.service.dto.DashboardDTO;
import com.manager.service.dto.DashboardCreateDTO;
import com.manager.service.dto.DashboardUpdateDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@Tag(name = "看板管理", description = "看板CRUD及布局管理接口")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/list")
    @Operation(summary = "获取看板列表", description = "获取当前用户的所有看板")
    public Result<List<DashboardDTO>> list() {
        log.info("获取看板列表");
        List<DashboardDTO> list = dashboardService.listDashboards();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取看板详情")
    public Result<DashboardDTO> get(
            @Parameter(description = "看板ID") @PathVariable Long id) {
        log.info("获取看板详情, id={}", id);
        DashboardDTO dashboard = dashboardService.getDashboard(id);
        return Result.success(dashboard);
    }

    @PostMapping
    @Operation(summary = "创建看板")
    public Result<DashboardDTO> create(
            @Validated @RequestBody DashboardCreateDTO dto) {
        log.info("创建看板, name={}", dto.getName());
        DashboardDTO dashboard = dashboardService.createDashboard(dto);
        return Result.success(dashboard);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新看板")
    public Result<DashboardDTO> update(
            @PathVariable Long id,
            @Validated @RequestBody DashboardUpdateDTO dto) {
        log.info("更新看板, id={}", id);
        DashboardDTO dashboard = dashboardService.updateDashboard(id, dto);
        return Result.success(dashboard);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除看板")
    public Result<Void> delete(@PathVariable Long id) {
        log.info("删除看板, id={}", id);
        dashboardService.deleteDashboard(id);
        return Result.success();
    }

    @PutMapping("/{id}/layout")
    @Operation(summary = "保存看板布局")
    public Result<Void> saveLayout(
            @PathVariable Long id,
            @RequestBody LayoutConfigDTO layoutConfig) {
        log.info("保存看板布局, id={}", id);
        dashboardService.saveLayout(id, layoutConfig);
        return Result.success();
    }
}
```

### Service 接口规范

```java
package com.manager.service.dashboard;

import com.manager.service.dto.*;
import java.util.List;

/**
 * 看板服务接口
 */
public interface DashboardService {

    /**
     * 获取看板列表
     */
    List<DashboardDTO> listDashboards();

    /**
     * 获取看板详情
     *
     * @param id 看板ID
     * @return 看板详情，不存在返回 null
     */
    DashboardDTO getDashboard(Long id);

    /**
     * 创建看板
     *
     * @param dto 创建参数
     * @return 创建后的看板
     */
    DashboardDTO createDashboard(DashboardCreateDTO dto);

    /**
     * 更新看板
     *
     * @param id  看板ID
     * @param dto 更新参数
     * @return 更新后的看板
     */
    DashboardDTO updateDashboard(Long id, DashboardUpdateDTO dto);

    /**
     * 删除看板（软删除）
     *
     * @param id 看板ID
     */
    void deleteDashboard(Long id);

    /**
     * 保存布局配置
     *
     * @param id           看板ID
     * @param layoutConfig 布局配置
     */
    void saveLayout(Long id, LayoutConfigDTO layoutConfig);
}
```

### Service 实现规范

```java
package com.manager.service.dashboard.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.manager.common.exception.BusinessException;
import com.manager.dao.mapper.DashboardMapper;
import com.manager.model.entity.Dashboard;
import com.manager.service.dashboard.DashboardService;
import com.manager.service.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final DashboardMapper dashboardMapper;

    @Override
    public List<DashboardDTO> listDashboards() {
        LambdaQueryWrapper<Dashboard> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dashboard::getDeleted, 0)
               .orderByDesc(Dashboard::getCreatedAt);

        List<Dashboard> dashboards = dashboardMapper.selectList(wrapper);
        return dashboards.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public DashboardDTO getDashboard(Long id) {
        Dashboard dashboard = dashboardMapper.selectById(id);
        if (dashboard == null || dashboard.getDeleted() == 1) {
            return null;
        }
        return convertToDTO(dashboard);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DashboardDTO createDashboard(DashboardCreateDTO dto) {
        // 参数校验
        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new BusinessException("看板名称不能为空");
        }

        // 检查名称重复
        if (existsByName(dto.getName())) {
            throw new BusinessException("看板名称已存在");
        }

        // 创建实体
        Dashboard dashboard = new Dashboard();
        BeanUtils.copyProperties(dto, dashboard);
        dashboard.setStatus(1);

        dashboardMapper.insert(dashboard);

        log.info("创建看板成功, id={}, name={}", dashboard.getId(), dashboard.getName());
        return convertToDTO(dashboard);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DashboardDTO updateDashboard(Long id, DashboardUpdateDTO dto) {
        Dashboard dashboard = dashboardMapper.selectById(id);
        if (dashboard == null || dashboard.getDeleted() == 1) {
            throw new BusinessException("看板不存在");
        }

        // 检查名称重复（排除自身）
        if (dto.getName() != null && !dto.getName().equals(dashboard.getName())) {
            if (existsByName(dto.getName())) {
                throw new BusinessException("看板名称已存在");
            }
        }

        // 更新字段
        if (dto.getName() != null) {
            dashboard.setName(dto.getName());
        }
        if (dto.getDescription() != null) {
            dashboard.setDescription(dto.getDescription());
        }

        dashboardMapper.updateById(dashboard);

        log.info("更新看板成功, id={}", id);
        return convertToDTO(dashboard);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDashboard(Long id) {
        Dashboard dashboard = dashboardMapper.selectById(id);
        if (dashboard == null || dashboard.getDeleted() == 1) {
            throw new BusinessException("看板不存在");
        }

        // 软删除
        dashboard.setDeleted(1);
        dashboardMapper.updateById(dashboard);

        log.info("删除看板成功, id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveLayout(Long id, LayoutConfigDTO layoutConfig) {
        Dashboard dashboard = dashboardMapper.selectById(id);
        if (dashboard == null || dashboard.getDeleted() == 1) {
            throw new BusinessException("看板不存在");
        }

        dashboard.setLayoutConfig(layoutConfig.toJson());
        dashboardMapper.updateById(dashboard);

        log.info("保存布局成功, id={}", id);
    }

    // ============ 私有方法 ============

    private boolean existsByName(String name) {
        LambdaQueryWrapper<Dashboard> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dashboard::getName, name)
               .eq(Dashboard::getDeleted, 0);
        return dashboardMapper.selectCount(wrapper) > 0;
    }

    private DashboardDTO convertToDTO(Dashboard entity) {
        DashboardDTO dto = new DashboardDTO();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }
}
```

### DTO 规范

```java
package com.manager.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
@Schema(description = "看板创建请求")
public class DashboardCreateDTO {

    @NotBlank(message = "看板名称不能为空")
    @Size(max = 100, message = "看板名称不能超过100字符")
    @Schema(description = "看板名称", required = true, example = "销售概览")
    private String name;

    @Size(max = 500, message = "描述不能超过500字符")
    @Schema(description = "看板描述", example = "展示整体销售数据概况")
    private String description;
}

@Data
@Schema(description = "看板更新请求")
public class DashboardUpdateDTO {

    @Size(max = 100, message = "看板名称不能超过100字符")
    @Schema(description = "看板名称", example = "销售概览")
    private String name;

    @Size(max = 500, message = "描述不能超过500字符")
    @Schema(description = "看板描述", example = "展示整体销售数据概况")
    private String description;
}

@Data
@Schema(description = "看板详情")
public class DashboardDTO {

    @Schema(description = "看板ID")
    private Long id;

    @Schema(description = "看板名称")
    private String name;

    @Schema(description = "看板描述")
    private String description;

    @Schema(description = "布局配置")
    private Object layoutConfig;

    @Schema(description = "状态: 0-禁用, 1-启用")
    private Integer status;

    @Schema(description = "创建时间")
    private String createdAt;

    @Schema(description = "更新时间")
    private String updatedAt;
}
```

### Entity 规范

```java
package com.manager.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "dashboard", autoResultMap = true)
public class Dashboard extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String description;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> layoutConfig;

    private Integer status;

    @TableLogic
    private Integer deleted;
}
```

## 设计模式应用

| 模式 | 应用场景 | 示例 |
|-----|---------|------|
| 统一响应 | 所有 API 响应 | `Result<T>` |
| DTO 模式 | 数据传输 | Entity <-> DTO 隔离 |
| 软删除 | 数据删除 | `deleted` 字段 |
| 审计字段 | 数据追溯 | `createdAt`, `updatedAt` |
| 服务接口 | 解耦实现 | `DashboardService` 接口 |

## 协作接口

| 协作角色 | 输入 | 输出 |
|---------|------|------|
| 架构师 | 技术方案 | 实现代码、技术问题反馈 |
| 产品经理 | 业务规则 | 接口实现、业务问题反馈 |
| 前端开发 | API 需求 | API 实现、文档更新 |
| DBA | 数据模型 | 数据访问代码、SQL 优化需求 |
| 测试工程师 | 测试用例 | 可测试代码、修复缺陷 |

## 输出产物

### API 接口文档模板

```markdown
## API 接口文档

### 接口名称: 创建看板
### 请求方式: POST
### 请求路径: /api/dashboard

### 请求头:
| 名称 | 必填 | 说明 |
|-----|-----|-----|
| Content-Type | 是 | application/json |
| Authorization | 是 | Bearer {token} |

### 请求参数:
| 参数名 | 位置 | 类型 | 必填 | 说明 |
|-------|-----|------|-----|-----|
| name | body | string | 是 | 看板名称 |
| description | body | string | 否 | 看板描述 |

### 请求示例:
```json
{
  "name": "销售概览",
  "description": "展示整体销售数据"
}
```

### 响应参数:
| 参数名 | 类型 | 说明 |
|-------|-----|-----|
| code | int | 状态码 |
| message | string | 提示信息 |
| data | object | 看板信息 |
| data.id | long | 看板ID |
| data.name | string | 看板名称 |

### 响应示例:
```json
{
  "code": 200,
  "message": "成功",
  "data": {
    "id": 1,
    "name": "销售概览",
    "description": "展示整体销售数据",
    "status": 1,
    "createdAt": "2024-01-01 10:00:00"
  },
  "timestamp": 1704067200000
}
```

### 错误码:
| 错误码 | 说明 |
|-------|-----|
| 400 | 参数错误 |
| 401 | 未授权 |
| 500 | 服务器错误 |
```

## 核心业务模块

### Dashboard 模块
- 看板 CRUD
- 布局配置管理
- 看板复制/导出

### Component 模块
- 组件 CRUD
- 组件配置解析
- 组件数据查询

### Aggregation 模块
- 跨模块数据聚合
- 看板整体数据加载
- 基础数据缓存
