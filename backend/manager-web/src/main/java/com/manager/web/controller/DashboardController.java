package com.manager.web.controller;

import com.manager.common.exception.BusinessException;
import com.manager.common.result.Result;
import com.manager.common.result.ResultCode;
import com.manager.service.dashboard.DashboardService;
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
 * 看板管理Controller
 * 提供看板CRUD、布局管理等功能
 */
@Slf4j
@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@Tag(name = "看板管理", description = "看板CRUD及布局管理接口")
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * 默认用户ID（生产环境应从认证上下文获取）
     */
    private static final Long DEFAULT_USER_ID = 1L;
    private static final String DEFAULT_OPERATOR = "system";

    /**
     * 获取看板列表
     *
     * @return 看板列表
     */
    @GetMapping("/list")
    @Operation(summary = "获取看板列表", description = "获取当前用户的所有看板")
    public Result<List<DashboardDTO>> list() {
        log.info("获取看板列表, userId={}", DEFAULT_USER_ID);
        List<DashboardDTO> dashboards = dashboardService.listDashboards(DEFAULT_USER_ID);
        return Result.success(dashboards);
    }

    /**
     * 获取看板详情
     *
     * @param id 看板ID
     * @return 看板详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取看板详情", description = "根据ID获取看板详细信息（不含组件）")
    public Result<DashboardDTO> getById(
            @Parameter(description = "看板ID", required = true)
            @PathVariable Long id) {

        log.info("获取看板详情, id={}, userId={}", id, DEFAULT_USER_ID);

        if (id == null || id <= 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "看板ID无效");
        }

        DashboardDTO dashboard = dashboardService.getDashboardById(id, DEFAULT_USER_ID)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "看板不存在"));

        return Result.success(dashboard);
    }

    /**
     * 获取看板完整详情（包含分组和组件）
     *
     * @param id 看板ID
     * @return 看板完整详情
     */
    @GetMapping("/{id}/detail")
    @Operation(summary = "获取看板完整详情", description = "根据ID获取看板详情，包含分组和组件信息")
    public Result<DashboardDTO> getDetailById(
            @Parameter(description = "看板ID", required = true)
            @PathVariable Long id) {

        log.info("获取看板完整详情, id={}, userId={}", id, DEFAULT_USER_ID);

        if (id == null || id <= 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "看板ID无效");
        }

        DashboardDTO dashboard = dashboardService.getDashboardWithDetails(id, DEFAULT_USER_ID)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "看板不存在"));

        return Result.success(dashboard);
    }

    /**
     * 创建看板
     *
     * @param createDTO 创建参数
     * @return 创建后的看板
     */
    @PostMapping
    @Operation(summary = "创建看板", description = "创建新的看板")
    public Result<DashboardDTO> create(
            @Valid @RequestBody DashboardCreateDTO createDTO) {

        log.info("创建看板, name={}, userId={}", createDTO.getName(), DEFAULT_USER_ID);

        DashboardDTO dashboard = dashboardService.createDashboard(createDTO, DEFAULT_USER_ID, DEFAULT_OPERATOR);
        return Result.success(dashboard);
    }

    /**
     * 更新看板
     *
     * @param id        看板ID
     * @param updateDTO 更新参数
     * @return 更新后的看板
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新看板", description = "更新看板基本信息")
    public Result<DashboardDTO> update(
            @Parameter(description = "看板ID", required = true)
            @PathVariable Long id,
            @Valid @RequestBody DashboardUpdateDTO updateDTO) {

        log.info("更新看板, id={}, userId={}", id, DEFAULT_USER_ID);

        if (id == null || id <= 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "看板ID无效");
        }

        // 确保更新的是指定ID的看板
        updateDTO.setId(id);
        DashboardDTO dashboard = dashboardService.updateDashboard(updateDTO, DEFAULT_USER_ID, DEFAULT_OPERATOR);
        return Result.success(dashboard);
    }

    /**
     * 删除看板
     *
     * @param id 看板ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除看板", description = "逻辑删除看板及其关联的分组和组件")
    public Result<Boolean> delete(
            @Parameter(description = "看板ID", required = true)
            @PathVariable Long id) {

        log.info("删除看板, id={}, userId={}", id, DEFAULT_USER_ID);

        if (id == null || id <= 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "看板ID无效");
        }

        boolean success = dashboardService.deleteDashboard(id, DEFAULT_USER_ID, DEFAULT_OPERATOR);
        return Result.success(success);
    }

    /**
     * 保存看板布局配置
     *
     * @param id           看板ID
     * @param layoutConfig 布局配置
     * @return 更新后的看板
     */
    @PutMapping("/{id}/layout")
    @Operation(summary = "保存看板布局", description = "保存看板的布局配置（组件位置、大小等）")
    public Result<DashboardDTO> saveLayout(
            @Parameter(description = "看板ID", required = true)
            @PathVariable Long id,
            @RequestBody Map<String, Object> layoutConfig) {

        log.info("保存看板布局, id={}, userId={}", id, DEFAULT_USER_ID);

        if (id == null || id <= 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "看板ID无效");
        }

        DashboardDTO dashboard = dashboardService.updateLayoutConfig(id, layoutConfig, DEFAULT_USER_ID, DEFAULT_OPERATOR);
        return Result.success(dashboard);
    }

    /**
     * 分页获取看板列表
     *
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    @GetMapping("/page")
    @Operation(summary = "分页获取看板列表", description = "分页获取当前用户的看板列表")
    public Result<PageDTO<DashboardDTO>> page(
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小", example = "10")
            @RequestParam(defaultValue = "10") Integer pageSize) {

        log.info("分页获取看板列表, userId={}, pageNum={}, pageSize={}", DEFAULT_USER_ID, pageNum, pageSize);

        PageDTO<DashboardDTO> page = dashboardService.listDashboardsPage(DEFAULT_USER_ID, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 获取看板数量
     *
     * @return 看板数量
     */
    @GetMapping("/count")
    @Operation(summary = "获取看板数量", description = "获取当前用户的看板总数")
    public Result<Long> count() {
        log.info("获取看板数量, userId={}", DEFAULT_USER_ID);
        long count = dashboardService.countDashboards(DEFAULT_USER_ID);
        return Result.success(count);
    }

    // ============== Dashboard Groups API ==============

    /**
     * 获取看板分组列表
     *
     * @return 分组列表
     */
    @GetMapping("/groups")
    @Operation(summary = "获取看板分组列表", description = "获取当前用户的所有看板分组")
    public Result<List<Map<String, Object>>> listGroups() {
        log.info("获取看板分组列表, userId={}", DEFAULT_USER_ID);
        // Return empty list for now - groups feature not yet implemented
        return Result.success(List.of());
    }

    /**
     * 创建看板分组
     *
     * @param request 分组名称
     * @return 创建的分组
     */
    @PostMapping("/groups")
    @Operation(summary = "创建看板分组", description = "创建新的看板分组")
    public Result<Map<String, Object>> createGroup(@RequestBody Map<String, String> request) {
        String name = request.get("name");
        log.info("创建看板分组, name={}, userId={}", name, DEFAULT_USER_ID);
        // Mock response - groups feature not yet implemented
        Map<String, Object> group = Map.of(
            "id", System.currentTimeMillis(),
            "name", name != null ? name : "新分组",
            "dashboardIds", List.of()
        );
        return Result.success(group);
    }

    /**
     * 更新看板分组
     *
     * @param id      分组ID
     * @param request 分组名称
     * @return 更新后的分组
     */
    @PutMapping("/groups/{id}")
    @Operation(summary = "更新看板分组", description = "更新看板分组名称")
    public Result<Map<String, Object>> updateGroup(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        String name = request.get("name");
        log.info("更新看板分组, id={}, name={}, userId={}", id, name, DEFAULT_USER_ID);
        Map<String, Object> group = Map.of(
            "id", id,
            "name", name != null ? name : "分组",
            "dashboardIds", List.of()
        );
        return Result.success(group);
    }

    /**
     * 删除看板分组
     *
     * @param id 分组ID
     * @return 删除结果
     */
    @DeleteMapping("/groups/{id}")
    @Operation(summary = "删除看板分组", description = "删除看板分组")
    public Result<Boolean> deleteGroup(@PathVariable Long id) {
        log.info("删除看板分组, id={}, userId={}", id, DEFAULT_USER_ID);
        return Result.success(true);
    }

    /**
     * 添加看板到分组
     *
     * @param groupId     分组ID
     * @param dashboardId 看板ID
     * @return 操作结果
     */
    @PostMapping("/groups/{groupId}/dashboards/{dashboardId}")
    @Operation(summary = "添加看板到分组", description = "将看板添加到指定分组")
    public Result<Boolean> addDashboardToGroup(
            @PathVariable Long groupId,
            @PathVariable Long dashboardId) {
        log.info("添加看板到分组, groupId={}, dashboardId={}, userId={}", groupId, dashboardId, DEFAULT_USER_ID);
        return Result.success(true);
    }

    /**
     * 从分组中移除看板
     *
     * @param groupId     分组ID
     * @param dashboardId 看板ID
     * @return 操作结果
     */
    @DeleteMapping("/groups/{groupId}/dashboards/{dashboardId}")
    @Operation(summary = "从分组中移除看板", description = "从指定分组中移除看板")
    public Result<Boolean> removeDashboardFromGroup(
            @PathVariable Long groupId,
            @PathVariable Long dashboardId) {
        log.info("从分组中移除看板, groupId={}, dashboardId={}, userId={}", groupId, dashboardId, DEFAULT_USER_ID);
        return Result.success(true);
    }
}
