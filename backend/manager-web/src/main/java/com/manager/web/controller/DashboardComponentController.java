package com.manager.web.controller;

import com.manager.common.exception.BusinessException;
import com.manager.common.result.Result;
import com.manager.common.result.ResultCode;
import com.manager.service.component.ComponentService;
import com.manager.service.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 看板组件Controller
 * 提供组件CRUD、数据查询等功能
 */
@Slf4j
@RestController
@RequestMapping("/component")
@RequiredArgsConstructor
@Tag(name = "看板组件管理", description = "看板组件CRUD及数据查询接口")
public class DashboardComponentController {

    private final ComponentService componentService;

    /**
     * 默认用户ID（生产环境应从认证上下文获取）
     */
    private static final Long DEFAULT_USER_ID = 1L;
    private static final String DEFAULT_OPERATOR = "system";

    /**
     * 创建组件
     *
     * @param createDTO 创建参数
     * @return 创建后的组件
     */
    @PostMapping
    @Operation(summary = "创建组件", description = "在指定看板中创建新组件")
    public Result<ComponentDTO> create(
            @Valid @RequestBody ComponentCreateDTO createDTO) {

        log.info("创建组件, name={}, dashboardId={}, userId={}",
                createDTO.getName(), createDTO.getDashboardId(), DEFAULT_USER_ID);

        ComponentDTO component = componentService.createComponent(createDTO, DEFAULT_USER_ID, DEFAULT_OPERATOR);
        return Result.success(component);
    }

    /**
     * 获取组件详情
     *
     * @param id 组件ID
     * @return 组件详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取组件详情", description = "根据ID获取组件详细信息")
    public Result<ComponentDTO> getById(
            @Parameter(description = "组件ID", required = true)
            @PathVariable Long id) {

        log.info("获取组件详情, id={}, userId={}", id, DEFAULT_USER_ID);

        if (id == null || id <= 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "组件ID无效");
        }

        ComponentDTO component = componentService.getComponentById(id, DEFAULT_USER_ID)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "组件不存在"));

        return Result.success(component);
    }

    /**
     * 更新组件
     *
     * @param id        组件ID
     * @param updateDTO 更新参数
     * @return 更新后的组件
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新组件", description = "更新组件配置信息")
    public Result<ComponentDTO> update(
            @Parameter(description = "组件ID", required = true)
            @PathVariable Long id,
            @Valid @RequestBody ComponentUpdateDTO updateDTO) {

        log.info("更新组件, id={}, userId={}", id, DEFAULT_USER_ID);

        if (id == null || id <= 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "组件ID无效");
        }

        // 确保更新的是指定ID的组件
        updateDTO.setId(id);
        ComponentDTO component = componentService.updateComponent(updateDTO, DEFAULT_USER_ID, DEFAULT_OPERATOR);
        return Result.success(component);
    }

    /**
     * 删除组件
     *
     * @param id 组件ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除组件", description = "逻辑删除组件")
    public Result<Boolean> delete(
            @Parameter(description = "组件ID", required = true)
            @PathVariable Long id) {

        log.info("删除组件, id={}, userId={}", id, DEFAULT_USER_ID);

        if (id == null || id <= 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "组件ID无效");
        }

        boolean success = componentService.deleteComponent(id, DEFAULT_USER_ID, DEFAULT_OPERATOR);
        return Result.success(success);
    }

    /**
     * 获取组件数据
     *
     * @param id 组件ID
     * @return 组件数据
     */
    @GetMapping("/{id}/data")
    @Operation(summary = "获取组件数据", description = "根据组件配置查询对应的数据")
    public Result<Map<String, Object>> getComponentData(
            @Parameter(description = "组件ID", required = true)
            @PathVariable Long id) {

        log.info("获取组件数据, id={}, userId={}", id, DEFAULT_USER_ID);

        if (id == null || id <= 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "组件ID无效");
        }

        Map<String, Object> data = componentService.getComponentData(id, DEFAULT_USER_ID);
        return Result.success(data);
    }

    /**
     * 获取看板的所有组件
     *
     * @param dashboardId 看板ID
     * @return 组件列表
     */
    @GetMapping("/dashboard/{dashboardId}")
    @Operation(summary = "获取看板组件列表", description = "获取指定看板的所有组件")
    public Result<List<ComponentDTO>> listByDashboard(
            @Parameter(description = "看板ID", required = true)
            @PathVariable Long dashboardId) {

        log.info("获取看板组件列表, dashboardId={}, userId={}", dashboardId, DEFAULT_USER_ID);

        if (dashboardId == null || dashboardId <= 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "看板ID无效");
        }

        List<ComponentDTO> components = componentService.listComponentsByDashboard(dashboardId, DEFAULT_USER_ID);
        return Result.success(components);
    }

    /**
     * 获取分组的所有组件
     *
     * @param groupId 分组ID
     * @return 组件列表
     */
    @GetMapping("/group/{groupId}")
    @Operation(summary = "获取分组组件列表", description = "获取指定分组的所有组件")
    public Result<List<ComponentDTO>> listByGroup(
            @Parameter(description = "分组ID", required = true)
            @PathVariable Long groupId) {

        log.info("获取分组组件列表, groupId={}, userId={}", groupId, DEFAULT_USER_ID);

        if (groupId == null || groupId <= 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "分组ID无效");
        }

        List<ComponentDTO> components = componentService.listComponentsByGroup(groupId, DEFAULT_USER_ID);
        return Result.success(components);
    }

    /**
     * 批量更新组件位置
     *
     * @param positions 位置信息列表
     * @return 更新结果
     */
    @PutMapping("/positions")
    @Operation(summary = "批量更新组件位置", description = "批量更新多个组件的位置和大小")
    public Result<Boolean> batchUpdatePositions(
            @RequestBody List<Map<String, Object>> positions) {

        log.info("批量更新组件位置, count={}, userId={}", positions.size(), DEFAULT_USER_ID);

        boolean success = componentService.batchUpdatePositions(positions, DEFAULT_USER_ID, DEFAULT_OPERATOR);
        return Result.success(success);
    }

    /**
     * 复制组件到指定看板
     *
     * @param id              源组件ID
     * @param targetDashboardId 目标看板ID
     * @return 新组件信息
     */
    @PostMapping("/{id}/copy")
    @Operation(summary = "复制组件", description = "复制组件到指定看板")
    public Result<ComponentDTO> copyComponent(
            @Parameter(description = "源组件ID", required = true)
            @PathVariable Long id,
            @Parameter(description = "目标看板ID", required = true)
            @RequestParam Long targetDashboardId) {

        log.info("复制组件, componentId={}, targetDashboardId={}, userId={}", id, targetDashboardId, DEFAULT_USER_ID);

        if (id == null || id <= 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "组件ID无效");
        }
        if (targetDashboardId == null || targetDashboardId <= 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "目标看板ID无效");
        }

        ComponentDTO component = componentService.copyComponent(id, targetDashboardId, DEFAULT_USER_ID, DEFAULT_OPERATOR);
        return Result.success(component);
    }
}
